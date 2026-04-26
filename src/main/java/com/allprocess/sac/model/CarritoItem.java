package com.allprocess.sac.model;

import java.math.BigDecimal;

public class CarritoItem {
    private Long productoId;
    private String codigo;
    private String nombre;
    private BigDecimal precioUnitario;
    private int cantidad;

    public CarritoItem() {}

    public CarritoItem(Producto p, int cantidad) {
        this.productoId = p.getId();
        this.codigo = p.getCodigo();
        this.nombre = p.getNombre();
        this.precioUnitario = p.getPrecio();
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        if (precioUnitario == null) return BigDecimal.ZERO;
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
