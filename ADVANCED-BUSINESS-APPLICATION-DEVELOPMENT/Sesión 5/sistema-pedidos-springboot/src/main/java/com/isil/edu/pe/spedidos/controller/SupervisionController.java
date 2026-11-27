package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteNoDisponibleException;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.service.PedidoService;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionController {

    private static final Logger log =
            LoggerFactory.getLogger(SupervisionController.class);

    private final PedidoService pedidoService;
    private final PedidoRevisionService pedidoRevisionService;
    private final PedidoReporteClient pedidoReporteClient;

    public SupervisionController(
            PedidoService pedidoService,
            PedidoRevisionService pedidoRevisionService,
            PedidoReporteClient pedidoReporteClient) {

        this.pedidoService = pedidoService;
        this.pedidoRevisionService = pedidoRevisionService;
        this.pedidoReporteClient = pedidoReporteClient;
    }

    // PA4: Listado y estadisticas mediante REST
    @GetMapping
    public String listar(Model model) {

        try {

            List<PedidoRevisionResponse> pendientes =
                    pedidoReporteClient.listarRevisiones("PENDIENTE");

            List<PedidoRevisionResponse> revisados =
                    pedidoReporteClient.listarRevisiones("REVISADO");

            EstadisticasRevisionResponse estadisticas =
                    pedidoReporteClient.obtenerEstadisticasRevision();

            List<PedidoRevisionResponse> pedidos =
                    new ArrayList<>();

            pedidos.addAll(pendientes);
            pedidos.addAll(revisados);

            model.addAttribute("pedidos", pedidos);
            model.addAttribute("estadisticas", estadisticas);
            model.addAttribute("reportesDisponible", true);

        } catch (PedidoReporteNoDisponibleException e) {

            log.warn("Servicio de reportes no disponible", e);

            model.addAttribute("pedidos",
                    pedidoService.listarPedidos());

            model.addAttribute("reportesDisponible", false);

            model.addAttribute("errorReportes",
                    "El servicio de reportes no esta disponible. "
                            + "Se muestra el listado local de pedidos.");
        }

        return "supervision-pedidos";
    }

    // PA4: Registro transaccional de revision
    @PostMapping("/{id}/revisar")
    public String revisar(
            @PathVariable("id") Long id,
            @RequestParam("observacion") String observacion,
            RedirectAttributes redirectAttributes) {

        try {

            pedidoRevisionService.revisarPedido(id, observacion);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Pedido revisado correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (RuntimeException e) {

            log.error("Error al revisar el pedido " + id, e);

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo registrar la revision del pedido.");
        }

        // Patron Post/Redirect/Get
        return "redirect:/supervision/pedidos";
    }
}
