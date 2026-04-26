package com.allprocess.sac.controller.trabajador;

import com.allprocess.sac.model.*;
import com.allprocess.sac.service.ClienteService;
import com.allprocess.sac.service.PedidoService;
import com.allprocess.sac.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trabajador")
public class TrabajadorController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;
    private final ClienteService clienteService;

    public TrabajadorController(PedidoService pedidoService,
                                ProductoService productoService,
                                ClienteService clienteService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
        this.clienteService = clienteService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("pendientes", pedidoService.contarPorEstado(EstadoPedido.PENDIENTE));
        model.addAttribute("enCamino", pedidoService.contarPorEstado(EstadoPedido.EN_CAMINO));
        model.addAttribute("entregados", pedidoService.contarPorEstado(EstadoPedido.ENTREGADO));
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("totalClientes", clienteService.listar().size());
        model.addAttribute("ultimosPedidos", pedidoService.listar().stream().limit(5).toList());
        model.addAttribute("seccionActiva", "dashboard");
        return "trabajador/dashboard";
    }

    @GetMapping("/pedidos")
    public String pedidos(@RequestParam(value = "q", required = false) String q,
                          @RequestParam(value = "estado", required = false) String estadoStr,
                          Model model) {
        EstadoPedido estado = null;
        if (estadoStr != null && !estadoStr.isBlank() && !"todos".equalsIgnoreCase(estadoStr)) {
            estado = EstadoPedido.fromEtiqueta(estadoStr);
        }
        model.addAttribute("pedidos", pedidoService.buscar(q, estado));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("estadoFiltro", estadoStr == null ? "todos" : estadoStr);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("seccionActiva", "pedidos");
        return "trabajador/pedidos";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String actualizarEstado(@PathVariable Long id,
                                   @RequestParam("estado") String estadoStr,
                                   RedirectAttributes ra) {
        EstadoPedido nuevo = EstadoPedido.fromEtiqueta(estadoStr);
        pedidoService.actualizarEstado(id, nuevo);
        ra.addFlashAttribute("mensaje", "Estado actualizado a " + nuevo.getEtiqueta());
        return "redirect:/trabajador/pedidos";
    }

    @GetMapping("/pedidos/nuevo")
    public String nuevoPedidoForm(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("numeroSugerido", pedidoService.generarNumeroOrden());
        model.addAttribute("seccionActiva", "pedidos");
        return "trabajador/pedido-nuevo";
    }

    @PostMapping("/pedidos/nuevo")
    public String nuevoPedidoSubmit(@RequestParam Long clienteId,
                                    @RequestParam(value = "productoIds", required = false) List<Long> productoIds,
                                    @RequestParam(value = "cantidades", required = false) List<Integer> cantidades,
                                    RedirectAttributes ra) {
        if (productoIds == null || productoIds.isEmpty()) {
            ra.addFlashAttribute("error", "Debes seleccionar al menos un producto.");
            return "redirect:/trabajador/pedidos/nuevo";
        }
        Cliente cliente = clienteService.obtener(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no existe"));
        Pedido pedido = new Pedido(pedidoService.generarNumeroOrden(), LocalDate.now(),
                cliente, EstadoPedido.PENDIENTE, BigDecimal.ZERO);
        for (int i = 0; i < productoIds.size(); i++) {
            Long pid = productoIds.get(i);
            int cant = (cantidades != null && i < cantidades.size() && cantidades.get(i) != null)
                    ? cantidades.get(i) : 1;
            if (cant <= 0) continue;
            Producto prod = productoService.obtener(pid).orElse(null);
            if (prod == null) continue;
            pedido.getDetalles().add(new DetallePedido(pedido, prod, cant, prod.getPrecio()));
        }
        if (pedido.getDetalles().isEmpty()) {
            ra.addFlashAttribute("error", "No se agregó ningún producto válido.");
            return "redirect:/trabajador/pedidos/nuevo";
        }
        pedidoService.guardar(pedido);
        ra.addFlashAttribute("mensaje", "Pedido " + pedido.getNumeroOrden() + " creado.");
        return "redirect:/trabajador/pedidos";
    }

    @GetMapping("/clientes")
    public String clientes(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("clientes", clienteService.buscarPorNombre(q));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("seccionActiva", "clientes");
        return "trabajador/clientes";
    }

    @GetMapping("/stock")
    public String stock(@RequestParam(value = "q", required = false) String q, Model model) {
        List<Producto> prods = (q != null && !q.isBlank())
                ? productoService.buscar(q) : productoService.listar();
        model.addAttribute("productos", prods);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("seccionActiva", "stock");
        return "trabajador/stock";
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        Map<String, Long> porEstado = new HashMap<>();
        for (EstadoPedido e : EstadoPedido.values()) {
            porEstado.put(e.getEtiqueta(), pedidoService.contarPorEstado(e));
        }
        BigDecimal totalIngresos = pedidoService.listar().stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("porEstado", porEstado);
        model.addAttribute("totalIngresos", totalIngresos);
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("totalClientes", clienteService.listar().size());
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("topProductos", productoService.listar().stream()
                .sorted((a, b) -> Integer.compare(b.getStock(), a.getStock())).limit(5).toList());
        model.addAttribute("seccionActiva", "reportes");
        return "trabajador/reportes";
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("seccionActiva", "perfil");
        return "trabajador/perfil";
    }
}
