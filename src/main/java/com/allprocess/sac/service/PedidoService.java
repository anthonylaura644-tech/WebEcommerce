package com.allprocess.sac.service;

import com.allprocess.sac.model.EstadoPedido;
import com.allprocess.sac.model.Pedido;
import com.allprocess.sac.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAllByOrderByFechaDescIdDesc();
    }

    public List<Pedido> listarPorCliente(Long clienteId) {
        if (clienteId == null) return List.of();
        return pedidoRepository.findByClienteIdOrderByFechaDescIdDesc(clienteId);
    }

    public List<Pedido> buscar(String q, EstadoPedido estado) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return pedidoRepository.buscar(query, estado);
    }

    public Optional<Pedido> obtener(Long id) {
        return pedidoRepository.findById(id);
    }

    public Pedido guardar(Pedido pedido) {
        pedido.recalcularTotal();
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido actualizarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + id));
        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    public void eliminar(Long id) {
        pedidoRepository.deleteById(id);
    }

    public long contarPorEstado(EstadoPedido estado) {
        return pedidoRepository.findByEstadoOrderByFechaDescIdDesc(estado).size();
    }

    public String generarNumeroOrden() {
        long count = pedidoRepository.count() + 1;
        return String.format("ORD-2026-%03d", count);
    }
}
