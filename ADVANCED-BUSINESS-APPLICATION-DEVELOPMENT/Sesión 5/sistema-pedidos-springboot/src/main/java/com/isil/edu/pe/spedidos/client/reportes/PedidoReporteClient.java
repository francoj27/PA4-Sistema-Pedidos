package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionResponse;

import java.util.List;

public interface PedidoReporteClient {

    ResumenPedidosResponse obtenerResumen();

    List<PedidoReporteResponse> buscarPorCliente(String cliente);

    List<ProductoVendidoResponse> listarProductosMasVendidos();

    // PA4: Consultar pedidos por estado de revision
    List<PedidoRevisionResponse> listarRevisiones(String estado);

    // PA4: Consultar estadisticas de revision
    EstadisticasRevisionResponse obtenerEstadisticasRevision();
}
