package com.isil.edu.pe.pedidos.reportes.repository;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PedidoRevisionReporteJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public PedidoRevisionReporteJdbcRepository(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    // PA4: Consultar pedidos segun estado de revision
    public List<PedidoRevisionDto> listarPorEstado(
            boolean revisado) {

        String sql = """
                SELECT
                    p.id,
                    p.cliente,
                    p.producto_nombre,
                    p.cantidad,
                    p.total,
                    p.revisado,
                    r.observacion,
                    r.fecha_revision
                FROM pedido p
                LEFT JOIN pedido_revision r
                    ON p.id = r.pedido_id
                WHERE p.revisado = ?
                ORDER BY p.id
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new PedidoRevisionDto(
                        rs.getLong("id"),
                        rs.getString("cliente"),
                        rs.getString("producto_nombre"),
                        rs.getInt("cantidad"),
                        rs.getBigDecimal("total"),
                        rs.getBoolean("revisado"),
                        rs.getString("observacion"),
                        rs.getObject(
                                "fecha_revision",
                                LocalDateTime.class)
                ),
                revisado
        );
    }

    // PA4: Obtener estadisticas de revision
    public EstadisticasRevisionDto obtenerEstadisticas() {

        String sql = """
                SELECT
                    COUNT(*) AS total_pedidos,

                    COALESCE(SUM(
                        CASE WHEN revisado = TRUE
                        THEN 1 ELSE 0 END
                    ), 0) AS total_revisados,

                    COALESCE(SUM(
                        CASE WHEN revisado = FALSE
                        THEN 1 ELSE 0 END
                    ), 0) AS total_pendientes,

                    COALESCE(ROUND(
                        100.0 * SUM(
                            CASE WHEN revisado = TRUE
                            THEN 1 ELSE 0 END
                        ) / NULLIF(COUNT(*), 0),
                        2
                    ), 0) AS porcentaje_revisado

                FROM pedido
                """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> new EstadisticasRevisionDto(
                        rs.getLong("total_pedidos"),
                        rs.getLong("total_revisados"),
                        rs.getLong("total_pendientes"),
                        rs.getBigDecimal("porcentaje_revisado")
                )
        );
    }
}