package com.vidacruz.asistente.infraestructura.kafka;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EventoPaciente(
        String tipo,
        UUID pacienteId,
        String nivel,
        String estadoAnterior,
        String estadoNuevo,
        OffsetDateTime timestamp) {
}