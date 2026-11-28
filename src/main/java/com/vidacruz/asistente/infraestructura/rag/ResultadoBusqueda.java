package com.vidacruz.asistente.infraestructura.rag;


public record ResultadoBusqueda(
        String protocolo,
        String seccion,
        double puntaje,
        String texto) {
}