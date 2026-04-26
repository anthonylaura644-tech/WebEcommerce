package com.allprocess.sac.model;

public enum EstadoPedido {
    PENDIENTE("Pendiente", "\uD83D\uDFE1", "amarillo"),
    EN_CAMINO("En camino", "\uD83D\uDD35", "azul"),
    ENTREGADO("Entregado", "\uD83D\uDFE2", "verde"),
    CANCELADO("Cancelado", "\u26AB", "gris");

    private final String etiqueta;
    private final String emoji;
    private final String color;

    EstadoPedido(String etiqueta, String emoji, String color) {
        this.etiqueta = etiqueta;
        this.emoji = emoji;
        this.color = color;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getColor() {
        return color;
    }

    public String getBadge() {
        return emoji + " " + etiqueta;
    }

    public static EstadoPedido fromEtiqueta(String etiqueta) {
        if (etiqueta == null) return PENDIENTE;
        for (EstadoPedido e : values()) {
            if (e.etiqueta.equalsIgnoreCase(etiqueta) || e.name().equalsIgnoreCase(etiqueta)) {
                return e;
            }
        }
        return PENDIENTE;
    }
}
