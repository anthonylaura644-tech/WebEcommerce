package com.allprocess.sac.controller;

import com.allprocess.sac.model.Producto;
import com.allprocess.sac.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private final ProductoService productoService;

    public CatalogoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String catalogo(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "categoria", required = false) String categoria,
                           Model model) {
        List<Producto> productos;
        if (q != null && !q.isBlank()) {
            productos = productoService.buscar(q);
        } else if (categoria != null && !categoria.isBlank() && !"todas".equalsIgnoreCase(categoria)) {
            productos = productoService.porCategoria(categoria);
        } else {
            productos = productoService.listar();
        }
        List<String> categorias = productoService.listar().stream()
                .map(Producto::getCategoria)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .sorted()
                .toList();
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("categoriaActiva", categoria == null ? "todas" : categoria);
        model.addAttribute("seccionActiva", "catalogo");
        return "catalogo";
    }
}
