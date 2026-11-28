package com.vidacruz.asistente.domain;

public record FragmentoProtocolo(
        String protocolo,   // "PROTO-001"
        String titulo,      // "Crisis Hipertensiva, manejo inicial"
        String seccion,     // "Medidas iniciales"
        String texto) {
}