package com.isil.edu.pe.pedidos.reportes.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class PedidoReporteControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .build();
    }

    @Test
    @DisplayName("Consultar pedidos pendientes")
    void debeConsultarPedidosPendientes() throws Exception {

        mockMvc.perform(get("/api/v1/pedidos/revisiones")
                        .param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Consultar pedidos revisados")
    void debeConsultarPedidosRevisados() throws Exception {

        mockMvc.perform(get("/api/v1/pedidos/revisiones")
                        .param("estado", "REVISADO"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Consultar estadisticas de revision")
    void debeConsultarEstadisticasRevision() throws Exception {

        mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalPedidos").isNumber())
                .andExpect(jsonPath("$.totalRevisados").isNumber())
                .andExpect(jsonPath("$.totalPendientes").isNumber())
                .andExpect(jsonPath("$.porcentajeRevisado").isNumber());
    }

    @Test
    @DisplayName("Rechazar estado de revision invalido")
    void debeRechazarEstadoInvalido() throws Exception {

        mockMvc.perform(get("/api/v1/pedidos/revisiones")
                        .param("estado", "INVALIDO"))
                .andExpect(status().isBadRequest());
    }
}