package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.service.PedidoRevisionReporteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoRevisionReporteController {

    private final PedidoRevisionReporteService service;

    public PedidoRevisionReporteController(
            PedidoRevisionReporteService service) {

        this.service = service;
    }

    // PA4: Endpoint de pedidos por estado de revision
    @GetMapping("/revisiones")
    public ResponseEntity<List<PedidoRevisionDto>> listarRevisiones(
            @RequestParam("estado") String estado) {

        try {

            List<PedidoRevisionDto> pedidos =
                    service.listarPorEstado(estado);

            return ResponseEntity.ok(pedidos);

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage(),
                    e
            );
        }
    }

    // PA4: Endpoint de estadisticas de revision
    @GetMapping("/estadisticas/revisiones")
    public ResponseEntity<EstadisticasRevisionDto>
    obtenerEstadisticas() {

        return ResponseEntity.ok(
                service.obtenerEstadisticas()
        );
    }
}