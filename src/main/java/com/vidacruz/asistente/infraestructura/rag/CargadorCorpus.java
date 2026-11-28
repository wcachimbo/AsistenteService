package com.vidacruz.asistente.infraestructura.rag;

import com.vidacruz.asistente.domain.CorpusProtocolos;
import com.vidacruz.asistente.domain.FragmentoProtocolo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CargadorCorpus {

    private static final Logger log = LoggerFactory.getLogger(CargadorCorpus.class);

    private final VectorStore vectorStore;

    public CargadorCorpus(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void cargar() {
        List<Document> documentos = CorpusProtocolos.fragmentos().stream()
                .map(this::aDocumento)
                .toList();

        try {
            vectorStore.add(documentos);   // aquí se calculan los embeddings
            log.info("Corpus cargado: {} fragmentos de protocolos", documentos.size());
        } catch (Exception e) {
            log.error("No se pudo cargar el corpus en el vector store", e);
        }
    }

    private Document aDocumento(FragmentoProtocolo f) {
        String texto = f.titulo() + ". " + f.seccion() + ": " + f.texto();

        Map<String, Object> metadata = Map.of(
                "protocolo", f.protocolo(),
                "seccion", f.seccion());

        return new Document(f.protocolo() + "-" + f.seccion(), texto, metadata);
    }
}
