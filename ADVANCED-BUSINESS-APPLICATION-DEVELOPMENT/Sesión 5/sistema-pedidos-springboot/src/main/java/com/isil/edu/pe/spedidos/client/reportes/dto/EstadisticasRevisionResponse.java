package com.isil.edu.pe.spedidos.client.reportes.dto;

import java.math.BigDecimal;

public record EstadisticasRevisionResponse(
        long totalPedidos,
        long totalRevisados,
        long totalPendientes,
        BigDecimal porcentajeRevisado
) {
    public long getTotalPedidos() {
        return totalPedidos;
    }

    public long getTotalRevisados() {
        return totalRevisados;
    }

    public long getTotalPendientes() {
        return totalPendientes;
    }

    public BigDecimal getPorcentajeRevisado() {
        return porcentajeRevisado;
    }
}
