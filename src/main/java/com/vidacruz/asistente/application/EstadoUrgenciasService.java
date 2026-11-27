package com.vidacruz.asistente.application;

import com.vidacruz.asistente.infraestructura.dto.EstadoUrgenciasResponse;
import com.vidacruz.asistente.infraestructura.kafka.EventoPaciente;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EstadoUrgenciasService {

    // Hash en Redis: campo = id del paciente, valor = su nivel
    private static final String CLAVE = "urgencias:activos";
    private static final List<String> NIVELES =
            List.of("CRITICO", "URGENTE", "URGENTE_2", "NO_URGENTE", "NO_URGENTE_2");

    private final ReactiveStringRedisTemplate redis;

    public EstadoUrgenciasService(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    // Actualiza
    public Mono<Void> aplicar(EventoPaciente evento) {
        String id = evento.pacienteId().toString();

        return switch (evento.tipo()) {
            // Registrado
            case "paciente_registrado", "paciente_en_consulta" ->
                    redis.opsForHash().put(CLAVE, id, evento.nivel()).then();

            // Alta
            case "paciente_alta" -> redis.opsForHash().remove(CLAVE, id).then();

            // Escalado
            default -> Mono.empty();
        };
    }


    public Mono<EstadoUrgenciasResponse> consultar() {
        return redis.opsForHash().values(CLAVE)
                .map(Object::toString)
                .collect(Collectors.groupingBy(nivel -> nivel, Collectors.counting()))
                .map(conteo -> {
                    // Todos los niveles aparecen, aunque tengan 0
                    Map<String, Long> porNivel = new LinkedHashMap<>();
                    long total = 0;
                    for (String nivel : NIVELES) {
                        long cantidad = conteo.getOrDefault(nivel, 0L);
                        porNivel.put(nivel, cantidad);
                        total += cantidad;
                    }
                    return new EstadoUrgenciasResponse(total, porNivel);
                });
    }
}