package com.allprocess.sac.service;

import com.allprocess.sac.model.Producto;
import com.allprocess.sac.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Optional<Producto> obtener(Long id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        productoRepository.deleteById(id);
    }

    public List<Producto> buscar(String texto) {
        if (texto == null || texto.isBlank()) return listar();
        return productoRepository
                .findByNombreContainingIgnoreCaseOrCodigoContainingIgnoreCase(texto, texto);
    }

    public List<Producto> porCategoria(String categoria) {
        if (categoria == null || categoria.isBlank() || "todas".equalsIgnoreCase(categoria)) {
            return listar();
        }
        return productoRepository.findByCategoriaIgnoreCase(categoria);
    }
}
