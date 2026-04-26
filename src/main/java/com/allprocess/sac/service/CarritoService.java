package com.allprocess.sac.service;

import com.allprocess.sac.model.CarritoItem;
import com.allprocess.sac.model.Producto;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CarritoService implements Serializable {

    private final List<CarritoItem> items = new ArrayList<>();

    public List<CarritoItem> getItems() {
        return items;
    }

    public int getTotalItems() {
        return items.stream().mapToInt(CarritoItem::getCantidad).sum();
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(CarritoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void agregar(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) return;
        for (CarritoItem it : items) {
            if (it.getProductoId().equals(producto.getId())) {
                it.setCantidad(it.getCantidad() + cantidad);
                return;
            }
        }
        items.add(new CarritoItem(producto, cantidad));
    }

    public void actualizar(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            quitar(productoId);
            return;
        }
        for (CarritoItem it : items) {
            if (it.getProductoId().equals(productoId)) {
                it.setCantidad(cantidad);
                return;
            }
        }
    }

    public void quitar(Long productoId) {
        items.removeIf(it -> it.getProductoId().equals(productoId));
    }

    public void vaciar() {
        items.clear();
    }
}
