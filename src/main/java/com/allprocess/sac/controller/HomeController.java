package com.allprocess.sac.controller;

import com.allprocess.sac.model.EstadoPedido;
import com.allprocess.sac.service.PedidoService;
import com.allprocess.sac.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;

    public HomeController(PedidoService pedidoService, ProductoService productoService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
    }

    @GetMapping({"/", "/inicio"})
    public String inicio(Model model) {
        model.addAttribute("titulo", "Inicio");
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("pendientes", pedidoService.contarPorEstado(EstadoPedido.PENDIENTE));
        model.addAttribute("enCamino", pedidoService.contarPorEstado(EstadoPedido.EN_CAMINO));
        model.addAttribute("entregados", pedidoService.contarPorEstado(EstadoPedido.ENTREGADO));
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("ultimosPedidos", pedidoService.listar().stream().limit(5).toList());
        model.addAttribute("seccionActiva", "inicio");
        return "inicio";
    }
}
