package com.isil.edu.pe.spedidos.client.reportes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoReporteRestClientTest {

    private RestClient restClient;
    private PedidoReporteRestClient cliente;

    @BeforeEach
    void setUp() {

        restClient = mock(RestClient.class);

        cliente = new PedidoReporteRestClient(
                restClient,
                "http://localhost:8083/pedidos-reportes-service/api/v1/pedidos"
        );
    }

    @Test
    void debeControlarServicioNoDisponibleAlConsultarRevisiones() {

        // Arrange
        when(restClient.get()).thenThrow(
                new ResourceAccessException("Connection refused")
        );

        // Act
        PedidoReporteNoDisponibleException excepcion =
                assertThrows(
                        PedidoReporteNoDisponibleException.class,
                        () -> cliente.listarRevisiones("PENDIENTE")
                );

        // Assert
        assertTrue(excepcion.getMessage().contains("no está disponible"));
        assertInstanceOf(
                ResourceAccessException.class,
                excepcion.getCause()
        );

        verify(restClient).get();
    }

    @Test
    void debeControlarServicioNoDisponibleAlConsultarEstadisticas() {

        // Arrange
        when(restClient.get()).thenThrow(
                new ResourceAccessException("Connection refused")
        );

        // Act
        PedidoReporteNoDisponibleException excepcion =
                assertThrows(
                        PedidoReporteNoDisponibleException.class,
                        () -> cliente.obtenerEstadisticasRevision()
                );

        // Assert
        assertTrue(excepcion.getMessage().contains("no está disponible"));
        assertInstanceOf(
                ResourceAccessException.class,
                excepcion.getCause()
        );

        verify(restClient).get();
    }

    @Test
    void debeRechazarEstadoDeRevisionInvalido() {

        // Arrange
        String estado = "INVALIDO";

        // Act
        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> cliente.listarRevisiones(estado)
                );

        // Assert
        assertEquals(
                "Estado de revision invalido.",
                excepcion.getMessage()
        );

        verifyNoInteractions(restClient);
    }
}
