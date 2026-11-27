package com.vidacruz.asistente.infraestructura.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidacruz.asistente.application.EstadoUrgenciasService;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.kafka.receiver.ReceiverRecord;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConsumidorEventos {

    private static final Logger log = LoggerFactory.getLogger(ConsumidorEventos.class);

    private final EstadoUrgenciasService servicio;
    private final ObjectMapper mapper;
    private final String servidores;
    private final String topic;
    private final String groupId;
    private final boolean habilitado;

    private Disposable suscripcion;

    public ConsumidorEventos(EstadoUrgenciasService servicio,
                             ObjectMapper mapper,
                             @Value("${asistente.kafka.bootstrap-servers}") String servidores,
                             @Value("${asistente.kafka.topic}") String topic,
                             @Value("${asistente.kafka.group-id}") String groupId,
                             @Value("${asistente.kafka.habilitado}") boolean habilitado) {
        this.servicio = servicio;
        this.mapper = mapper;
        this.servidores = servidores;
        this.topic = topic;
        this.groupId = groupId;
        this.habilitado = habilitado;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        if (!habilitado) {
            log.info("Consumidor de eventos deshabilitado");
            return;
        }

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, servidores);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        ReceiverOptions<String, String> opciones = ReceiverOptions.<String, String>create(props)
                .subscription(List.of(topic));

        suscripcion = KafkaReceiver.create(opciones)
                .receive()
                .concatMap(this::procesar)
                .doOnError(error -> log.error("Falló el consumo de eventos, se reintenta", error))
                .retryWhen(Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(2))
                        .maxBackoff(Duration.ofSeconds(30)))
                .subscribe();

        log.info("Consumidor escuchando el topic {} (grupo {})", topic, groupId);
    }

    private Mono<Void> procesar(ReceiverRecord<String, String> registro) {
        return parsear(registro.value())
                .flatMap(servicio::aplicar)
                .then(Mono.fromRunnable(() -> registro.receiverOffset().acknowledge()));
    }

    private Mono<EventoPaciente> parsear(String json) {
        return Mono.fromCallable(() -> mapper.readValue(json, EventoPaciente.class))
                .onErrorResume(error -> {
                    log.error("Mensaje inválido, se omite: {}", json, error);
                    return Mono.empty();
                });
    }

    @PreDestroy
    public void detener() {
        if (suscripcion != null) {
            suscripcion.dispose();
        }
    }
}
