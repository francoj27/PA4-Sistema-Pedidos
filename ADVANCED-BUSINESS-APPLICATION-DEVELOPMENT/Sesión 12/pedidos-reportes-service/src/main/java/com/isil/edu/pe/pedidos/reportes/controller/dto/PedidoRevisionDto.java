package com.isil.edu.pe.pedidos.reportes.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoRevisionDto(
        Long id,
        String cliente,
        String productoNombre,
        int cantidad,
        BigDecimal total,
        boolean revisado,
        String observacion,
        LocalDateTime fechaRevision
) {
}