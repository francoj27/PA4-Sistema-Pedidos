package com.isil.edu.pe.spedidos.service;

import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoRevisionService {

    private final PedidoRevisionJdbcRepository revisionRepository;

    public PedidoRevisionService(
            PedidoRevisionJdbcRepository revisionRepository) {

        this.revisionRepository = revisionRepository;
    }

    @Transactional
    public void revisarPedido(Long pedidoId, String observacion) {

        // Validar identificador del pedido
        if (pedidoId == null || pedidoId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del pedido no es valido."
            );
        }

        // Validar observacion
        if (observacion == null || observacion.isBlank()) {
            throw new IllegalArgumentException(
                    "La observacion es obligatoria."
            );
        }

        // Verificar que el pedido exista
        if (!revisionRepository.existePedido(pedidoId)) {
            throw new IllegalArgumentException(
                    "El pedido no existe."
            );
        }

        // Primera operacion: actualizar estado
        int actualizados =
                revisionRepository.marcarComoRevisado(pedidoId);

        if (actualizados != 1) {
            throw new IllegalStateException(
                    "El pedido ya fue revisado o no esta disponible."
            );
        }

        // Segunda operacion: registrar revision
        int registrados =
                revisionRepository.registrarRevision(
                        pedidoId,
                        observacion.trim()
                );

        if (registrados != 1) {
            throw new IllegalStateException(
                    "No se pudo registrar la revision."
            );
        }
    }
}
