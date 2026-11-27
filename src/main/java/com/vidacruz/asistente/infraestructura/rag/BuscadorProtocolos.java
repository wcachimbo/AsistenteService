package com.vidacruz.asistente.infraestructura.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Component
public class BuscadorProtocolos {

    private final VectorStore vectorStore;

    public BuscadorProtocolos(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }


    public Mono<List<ResultadoBusqueda>> buscar(String pregunta, int cantidad) {
        return Mono.fromCallable(() -> vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(pregunta)
                                .topK(cantidad)
                                .similarityThreshold(0.0)
                                .build()))
                // Spring AI es bloqueante: lo mandamos a un hilo aparte, lejos del event loop
                .subscribeOn(Schedulers.boundedElastic())
                .map(documentos -> documentos.stream().map(this::aResultado).toList());
    }

    private ResultadoBusqueda aResultado(Document d) {
        return new ResultadoBusqueda(
                String.valueOf(d.getMetadata().get("protocolo")),
                String.valueOf(d.getMetadata().get("seccion")),
                d.getScore() == null ? 0.0 : d.getScore(),
                d.getText());
    }
}
