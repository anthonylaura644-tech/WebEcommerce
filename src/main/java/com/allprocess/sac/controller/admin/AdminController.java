package com.allprocess.sac.controller.admin;

import com.allprocess.sac.model.*;
import com.allprocess.sac.service.ClienteService;
import com.allprocess.sac.service.PedidoService;
import com.allprocess.sac.service.ProductoService;
import com.allprocess.sac.service.UsuarioService;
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
@RequestMapping("/admin")
public class AdminController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public AdminController(PedidoService pedidoService, ProductoService productoService,
                           ClienteService clienteService, UsuarioService usuarioService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("pendientes", pedidoService.contarPorEstado(EstadoPedido.PENDIENTE));
        model.addAttribute("enCamino", pedidoService.contarPorEstado(EstadoPedido.EN_CAMINO));
        model.addAttribute("entregados", pedidoService.contarPorEstado(EstadoPedido.ENTREGADO));
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("totalClientes", clienteService.listar().size());
        model.addAttribute("totalUsuarios", usuarioService.listar().size());
        model.addAttribute("ultimosPedidos", pedidoService.listar().stream().limit(5).toList());
        model.addAttribute("seccionActiva", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/pedidos")
    public String pedidos(@RequestParam(value = "q", required = false) String q,
                          @RequestParam(value = "estado", required = false) String estadoStr,
                          Model model) {
        EstadoPedido estado = (estadoStr != null && !estadoStr.isBlank() && !"todos".equalsIgnoreCase(estadoStr))
                ? EstadoPedido.fromEtiqueta(estadoStr) : null;
        model.addAttribute("pedidos", pedidoService.buscar(q, estado));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("estadoFiltro", estadoStr == null ? "todos" : estadoStr);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("seccionActiva", "pedidos");
        return "admin/pedidos";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String actualizarEstado(@PathVariable Long id, @RequestParam("estado") String estadoStr,
                                   RedirectAttributes ra) {
        EstadoPedido nuevo = EstadoPedido.fromEtiqueta(estadoStr);
        pedidoService.actualizarEstado(id, nuevo);
        ra.addFlashAttribute("mensaje", "Estado actualizado a " + nuevo.getEtiqueta());
        return "redirect:/admin/pedidos";
    }

    @PostMapping("/pedidos/{id}/eliminar")
    public String eliminarPedido(@PathVariable Long id, RedirectAttributes ra) {
        pedidoService.eliminar(id);
        ra.addFlashAttribute("mensaje", "Pedido eliminado");
        return "redirect:/admin/pedidos";
    }

    @GetMapping("/pedidos/nuevo")
    public String nuevoPedidoForm(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("numeroSugerido", pedidoService.generarNumeroOrden());
        model.addAttribute("seccionActiva", "pedidos");
        return "admin/pedido-nuevo";
    }

    @PostMapping("/pedidos/nuevo")
    public String nuevoPedidoSubmit(@RequestParam Long clienteId,
                                    @RequestParam(value = "productoIds", required = false) List<Long> productoIds,
                                    @RequestParam(value = "cantidades", required = false) List<Integer> cantidades,
                                    RedirectAttributes ra) {
        if (productoIds == null || productoIds.isEmpty()) {
            ra.addFlashAttribute("error", "Debes seleccionar al menos un producto.");
            return "redirect:/admin/pedidos/nuevo";
        }
        Cliente cliente = clienteService.obtener(clienteId).orElseThrow();
        Pedido pedido = new Pedido(pedidoService.generarNumeroOrden(), LocalDate.now(),
                cliente, EstadoPedido.PENDIENTE, BigDecimal.ZERO);
        for (int i = 0; i < productoIds.size(); i++) {
            int cant = (cantidades != null && i < cantidades.size() && cantidades.get(i) != null)
                    ? cantidades.get(i) : 1;
            if (cant <= 0) continue;
            Producto prod = productoService.obtener(productoIds.get(i)).orElse(null);
            if (prod == null) continue;
            pedido.getDetalles().add(new DetallePedido(pedido, prod, cant, prod.getPrecio()));
        }
        if (pedido.getDetalles().isEmpty()) {
            ra.addFlashAttribute("error", "No se agregó ningún producto válido.");
            return "redirect:/admin/pedidos/nuevo";
        }
        pedidoService.guardar(pedido);
        ra.addFlashAttribute("mensaje", "Pedido " + pedido.getNumeroOrden() + " creado.");
        return "redirect:/admin/pedidos";
    }

    // ----- CLIENTES CRUD -----
    @GetMapping("/clientes")
    public String clientes(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("clientes", clienteService.buscarPorNombre(q));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("seccionActiva", "clientes");
        return "admin/clientes";
    }

    @GetMapping("/clientes/nuevo")
    public String clienteNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("seccionActiva", "clientes");
        return "admin/cliente-form";
    }

    @GetMapping("/clientes/{id}/editar")
    public String clienteEditar(@PathVariable Long id, Model model) {
        Cliente c = clienteService.obtener(id).orElseThrow();
        model.addAttribute("cliente", c);
        model.addAttribute("seccionActiva", "clientes");
        return "admin/cliente-form";
    }

    @PostMapping("/clientes/guardar")
    public String clienteGuardar(@ModelAttribute Cliente cliente, RedirectAttributes ra) {
        clienteService.guardar(cliente);
        ra.addFlashAttribute("mensaje", "Cliente guardado");
        return "redirect:/admin/clientes";
    }

    @PostMapping("/clientes/{id}/eliminar")
    public String clienteEliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            clienteService.eliminar(id);
            ra.addFlashAttribute("mensaje", "Cliente eliminado");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se pudo eliminar (tiene pedidos asociados).");
        }
        return "redirect:/admin/clientes";
    }

    // ----- PRODUCTOS CRUD -----
    @GetMapping("/productos")
    public String productos(@RequestParam(value = "q", required = false) String q, Model model) {
        List<Producto> prods = (q != null && !q.isBlank())
                ? productoService.buscar(q) : productoService.listar();
        model.addAttribute("productos", prods);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("seccionActiva", "productos");
        return "admin/productos";
    }

    @GetMapping("/productos/nuevo")
    public String productoNuevo(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("seccionActiva", "productos");
        return "admin/producto-form";
    }

    @GetMapping("/productos/{id}/editar")
    public String productoEditar(@PathVariable Long id, Model model) {
        Producto p = productoService.obtener(id).orElseThrow();
        model.addAttribute("producto", p);
        model.addAttribute("seccionActiva", "productos");
        return "admin/producto-form";
    }

    @PostMapping("/productos/guardar")
    public String productoGuardar(@ModelAttribute Producto producto, RedirectAttributes ra) {
        productoService.guardar(producto);
        ra.addFlashAttribute("mensaje", "Producto guardado");
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String productoEliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productoService.eliminar(id);
            ra.addFlashAttribute("mensaje", "Producto eliminado");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se pudo eliminar el producto.");
        }
        return "redirect:/admin/productos";
    }

    @GetMapping("/stock")
    public String stock(Model model) {
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("seccionActiva", "stock");
        return "admin/stock";
    }

    // ----- USUARIOS CRUD -----
    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("seccionActiva", "usuarios");
        return "admin/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String usuarioNuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", RolUsuario.values());
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("seccionActiva", "usuarios");
        return "admin/usuario-form";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String usuarioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", usuarioService.obtener(id).orElseThrow());
        model.addAttribute("roles", RolUsuario.values());
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("seccionActiva", "usuarios");
        return "admin/usuario-form";
    }

    @PostMapping("/usuarios/guardar")
    public String usuarioGuardar(@ModelAttribute Usuario usuario, RedirectAttributes ra) {
        if (usuario.getRol() != RolUsuario.CLIENTE) usuario.setClienteId(null);
        usuarioService.guardar(usuario);
        ra.addFlashAttribute("mensaje", "Usuario guardado");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/eliminar")
    public String usuarioEliminar(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Usuario actual = (Usuario) session.getAttribute("usuario");
        if (actual != null && actual.getId().equals(id)) {
            ra.addFlashAttribute("error", "No puedes eliminar tu propio usuario.");
            return "redirect:/admin/usuarios";
        }
        usuarioService.eliminar(id);
        ra.addFlashAttribute("mensaje", "Usuario eliminado");
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        Map<String, Long> porEstado = new HashMap<>();
        for (EstadoPedido e : EstadoPedido.values()) {
            porEstado.put(e.getEtiqueta(), pedidoService.contarPorEstado(e));
        }
        BigDecimal totalIngresos = pedidoService.listar().stream()
                .map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("porEstado", porEstado);
        model.addAttribute("totalIngresos", totalIngresos);
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("totalClientes", clienteService.listar().size());
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("totalUsuarios", usuarioService.listar().size());
        model.addAttribute("topProductos", productoService.listar().stream()
                .sorted((a, b) -> Integer.compare(b.getStock(), a.getStock())).limit(5).toList());
        model.addAttribute("seccionActiva", "reportes");
        return "admin/reportes";
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("seccionActiva", "perfil");
        return "admin/perfil";
    }
}
