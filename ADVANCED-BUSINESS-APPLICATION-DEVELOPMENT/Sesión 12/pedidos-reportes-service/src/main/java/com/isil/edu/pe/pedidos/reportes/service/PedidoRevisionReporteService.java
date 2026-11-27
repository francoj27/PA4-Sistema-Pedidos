package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionReporteJdbcRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class PedidoRevisionReporteService {

    private final PedidoRevisionReporteJdbcRepository repository;

    public PedidoRevisionReporteService(
            PedidoRevisionReporteJdbcRepository repository) {

        this.repository = repository;
    }

    // PA4: Listado de pedidos por estado de revision
    public List<PedidoRevisionDto> listarPorEstado(
            String estado) {

        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio."
            );
        }

        String estadoNormalizado =
                estado.trim().toUpperCase(Locale.ROOT);

        return switch (estadoNormalizado) {

            case "PENDIENTE" ->
                    repository.listarPorEstado(false);

            case "REVISADO" ->
                    repository.listarPorEstado(true);

            default ->
                    throw new IllegalArgumentException(
                            "Estado invalido. Debe ser PENDIENTE o REVISADO."
                    );
        };
    }

    // PA4: Consultar estadisticas de revision
    public EstadisticasRevisionDto obtenerEstadisticas() {

        return repository.obtenerEstadisticas();
    }
}