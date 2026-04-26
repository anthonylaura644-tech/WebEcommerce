package com.allprocess.sac.controller.cliente;

import com.allprocess.sac.model.*;
import com.allprocess.sac.service.CarritoService;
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
import java.util.List;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    private final ProductoService productoService;
    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final CarritoService carritoService;

    public ClienteController(ProductoService productoService,
                             PedidoService pedidoService,
                             ClienteService clienteService,
                             CarritoService carritoService) {
        this.productoService = productoService;
        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
        this.carritoService = carritoService;
    }

    private Usuario sessionUser(HttpSession s) {
        return (Usuario) s.getAttribute("usuario");
    }

    @GetMapping("/inicio")
    public String inicio(HttpSession session, Model model) {
        Usuario u = sessionUser(session);
        List<Pedido> mios = pedidoService.listarPorCliente(u.getClienteId());
        model.addAttribute("misPedidos", mios.stream().limit(4).toList());
        model.addAttribute("totalMisPedidos", mios.size());
        model.addAttribute("totalProductos", productoService.listar().size());
        model.addAttribute("destacados", productoService.listar().stream().limit(4).toList());
        model.addAttribute("seccionActiva", "inicio");
        return "cliente/inicio";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "categoria", required = false) String categoria,
                           Model model) {
        return verCatalogo(q, categoria, model, "catalogo");
    }

    @GetMapping("/productos")
    public String productos(@RequestParam(value = "q", required = false) String q,
                            @RequestParam(value = "categoria", required = false) String categoria,
                            Model model) {
        return verCatalogo(q, categoria, model, "productos");
    }

    private String verCatalogo(String q, String categoria, Model model, String seccion) {
        List<Producto> productos;
        if (q != null && !q.isBlank()) productos = productoService.buscar(q);
        else if (categoria != null && !categoria.isBlank() && !"todas".equalsIgnoreCase(categoria))
            productos = productoService.porCategoria(categoria);
        else productos = productoService.listar();

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", productoService.listar().stream()
                .map(Producto::getCategoria).filter(c -> c != null && !c.isBlank()).distinct().sorted().toList());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("categoriaActiva", categoria == null ? "todas" : categoria);
        model.addAttribute("seccionActiva", seccion);
        return "cliente/catalogo";
    }

    @PostMapping("/carrito/agregar")
    public String agregarCarrito(@RequestParam Long productoId,
                                 @RequestParam(defaultValue = "1") int cantidad,
                                 RedirectAttributes ra) {
        productoService.obtener(productoId).ifPresent(p -> carritoService.agregar(p, cantidad));
        ra.addFlashAttribute("mensaje", "Producto agregado al carrito");
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizarCarrito(@RequestParam Long productoId,
                                    @RequestParam int cantidad) {
        carritoService.actualizar(productoId, cantidad);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/quitar")
    public String quitarCarrito(@RequestParam Long productoId) {
        carritoService.quitar(productoId);
        return "redirect:/cliente/carrito";
    }

    @GetMapping("/carrito")
    public String carrito(Model model) {
        model.addAttribute("items", carritoService.getItems());
        model.addAttribute("total", carritoService.getTotal());
        model.addAttribute("seccionActiva", "carrito");
        return "cliente/carrito";
    }

    @PostMapping("/carrito/checkout")
    public String checkout(HttpSession session, RedirectAttributes ra) {
        Usuario u = sessionUser(session);
        if (u.getClienteId() == null) {
            ra.addFlashAttribute("error", "Tu usuario no tiene cliente vinculado.");
            return "redirect:/cliente/carrito";
        }
        if (carritoService.getItems().isEmpty()) {
            ra.addFlashAttribute("error", "El carrito está vacío.");
            return "redirect:/cliente/carrito";
        }
        Cliente cliente = clienteService.obtener(u.getClienteId()).orElseThrow();
        Pedido pedido = new Pedido(pedidoService.generarNumeroOrden(), LocalDate.now(),
                cliente, EstadoPedido.PENDIENTE, BigDecimal.ZERO);
        for (CarritoItem it : carritoService.getItems()) {
            Producto prod = productoService.obtener(it.getProductoId()).orElseThrow();
            pedido.getDetalles().add(new DetallePedido(pedido, prod, it.getCantidad(), prod.getPrecio()));
        }
        pedidoService.guardar(pedido);
        carritoService.vaciar();
        ra.addFlashAttribute("mensaje", "Pedido " + pedido.getNumeroOrden() + " creado correctamente.");
        return "redirect:/cliente/pedidos";
    }

    @GetMapping("/pedidos")
    public String misPedidos(HttpSession session, Model model) {
        Usuario u = sessionUser(session);
        model.addAttribute("pedidos", pedidoService.listarPorCliente(u.getClienteId()));
        model.addAttribute("seccionActiva", "pedidos");
        return "cliente/pedidos";
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        Usuario u = sessionUser(session);
        Cliente c = u.getClienteId() != null ? clienteService.obtener(u.getClienteId()).orElse(null) : null;
        model.addAttribute("cliente", c);
        model.addAttribute("seccionActiva", "perfil");
        return "cliente/perfil";
    }
}
