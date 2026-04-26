package com.allprocess.sac.model;

public enum RolUsuario {
    ADMIN("Administrador"),
    TRABAJADOR("Trabajador"),
    CLIENTE("Cliente");

    private final String etiqueta;

    RolUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
