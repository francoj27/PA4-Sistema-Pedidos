package com.isil.edu.pe.spedidos.client.reportes.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoRevisionResponse(
        Long id,
        String cliente,
        String productoNombre,
        int cantidad,
        BigDecimal total,
        boolean revisado,
        String observacion,
        LocalDateTime fechaRevision
) {
    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public boolean isRevisado() {
        return revisado;
    }

    public String getObservacion() {
        return observacion;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }
}
