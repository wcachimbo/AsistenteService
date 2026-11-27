package com.vidacruz.asistente.infraestructura.dto;

import java.util.Map;

public record EstadoUrgenciasResponse(
        long totalActivos,
        Map<String, Long> porNivel) {
}