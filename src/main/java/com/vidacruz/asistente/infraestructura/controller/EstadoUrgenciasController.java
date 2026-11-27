package com.vidacruz.asistente.infraestructura.controller;

import com.vidacruz.asistente.application.EstadoUrgenciasService;
import com.vidacruz.asistente.infraestructura.dto.EstadoUrgenciasResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/asistente")
public class EstadoUrgenciasController {

    private final EstadoUrgenciasService servicio;

    public EstadoUrgenciasController(EstadoUrgenciasService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/estado-urgencias")
    public Mono<EstadoUrgenciasResponse> estado() {
        return servicio.consultar();
    }
}