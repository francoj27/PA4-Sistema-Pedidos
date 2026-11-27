package com.isil.edu.pe.spedidos.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoRevisionJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public PedidoRevisionJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int marcarComoRevisado(Long pedidoId) {

        String sql = """
                UPDATE pedido
                SET revisado = TRUE
                WHERE id = ?
                AND revisado = FALSE
                """;

        return jdbcTemplate.update(sql, pedidoId);
    }

    public int registrarRevision(Long pedidoId, String observacion) {

        String sql = """
                INSERT INTO pedido_revision
                (pedido_id, observacion, fecha_revision)
                VALUES (?, ?, CURRENT_TIMESTAMP)
                """;

        return jdbcTemplate.update(
                sql,
                pedidoId,
                observacion
        );
    }

    public boolean existePedido(Long pedidoId) {

        String sql = """
                SELECT COUNT(*)
                FROM pedido
                WHERE id = ?
                """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                pedidoId
        );

        return cantidad != null && cantidad > 0;
    }
}
