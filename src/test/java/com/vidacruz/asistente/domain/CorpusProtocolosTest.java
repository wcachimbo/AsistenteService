package com.vidacruz.asistente.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CorpusProtocolosTest {

    @Test
    void contieneLosTresProtocolosObligatorios() {
        List<FragmentoProtocolo> fragmentos = CorpusProtocolos.fragmentos();

        Set<String> protocolos = fragmentos.stream()
                .map(FragmentoProtocolo::protocolo)
                .collect(Collectors.toSet());

        assertEquals(Set.of("PROTO-001", "PROTO-002", "PROTO-003"), protocolos);
    }

    @Test
    void todoFragmentoTieneSeccionYTexto() {
        for (FragmentoProtocolo f : CorpusProtocolos.fragmentos()) {
            assertFalse(f.seccion().isBlank());
            assertFalse(f.texto().isBlank());
        }
    }
}
