package com.vidacruz.asistente.infraestructura.controller;


import com.vidacruz.asistente.infraestructura.rag.BuscadorProtocolos;
import com.vidacruz.asistente.infraestructura.rag.ResultadoBusqueda;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

// TEMPORAL
@Profile("dev")
@RestController
@RequestMapping("/asistente/debug")
public class DebugBusquedaController {

    private final BuscadorProtocolos buscador;

    public DebugBusquedaController(BuscadorProtocolos buscador) {
        this.buscador = buscador;
    }

    @GetMapping("/buscar")
    public Mono<List<ResultadoBusqueda>> buscar(@RequestParam String q) {
        return buscador.buscar(q, 4);
    }
}