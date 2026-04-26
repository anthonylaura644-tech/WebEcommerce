package com.allprocess.sac.controller;

import com.allprocess.sac.model.EstadoPedido;
import com.allprocess.sac.model.Pedido;
import com.allprocess.sac.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String gestionPedidos(@RequestParam(value = "q", required = false) String q,
                                 @RequestParam(value = "estado", required = false) String estadoStr,
                                 Model model) {
        EstadoPedido estado = null;
        if (estadoStr != null && !estadoStr.isBlank() && !"todos".equalsIgnoreCase(estadoStr)) {
            estado = EstadoPedido.fromEtiqueta(estadoStr);
        }
        List<Pedido> pedidos = pedidoService.buscar(q, estado);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("estadoFiltro", estadoStr == null ? "todos" : estadoStr);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("seccionActiva", "pedidos");
        return "gestion-pedidos";
    }

    @PostMapping("/{id}/estado")
    public String actualizarEstado(@PathVariable Long id,
                                   @RequestParam("estado") String estadoStr,
                                   RedirectAttributes ra) {
        EstadoPedido nuevo = EstadoPedido.fromEtiqueta(estadoStr);
        pedidoService.actualizarEstado(id, nuevo);
        ra.addFlashAttribute("mensaje", "Estado del pedido actualizado a " + nuevo.getEtiqueta());
        return "redirect:/pedidos";
    }
}
