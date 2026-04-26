package com.allprocess.sac.repository;

import com.allprocess.sac.model.EstadoPedido;
import com.allprocess.sac.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByNumeroOrden(String numeroOrden);

    List<Pedido> findAllByOrderByFechaDescIdDesc();

    List<Pedido> findByEstadoOrderByFechaDescIdDesc(EstadoPedido estado);

    List<Pedido> findByClienteIdOrderByFechaDescIdDesc(Long clienteId);

    @Query("""
            SELECT p FROM Pedido p
            WHERE (:estado IS NULL OR p.estado = :estado)
              AND (
                 :q IS NULL
                 OR LOWER(p.numeroOrden) LIKE LOWER(CONCAT('%', :q, '%'))
                 OR LOWER(p.cliente.nombre) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            ORDER BY p.fecha DESC, p.id DESC
            """)
    List<Pedido> buscar(@Param("q") String q, @Param("estado") EstadoPedido estado);
}
