package com.inmobiliaria.security;

import java.io.Serializable;
import java.util.UUID;

public record SesionUsuario(String correo, String rol, String tokenCsrf) implements Serializable {

    public static final String ATRIBUTO = "usuarioLogueado";

    public SesionUsuario(String correo, String rol) {
        this(correo, rol, UUID.randomUUID().toString());
    }

    public boolean administrador() {
        return "ADMIN".equals(rol);
    }

    public boolean asesor() {
        return "ASESOR".equals(rol);
    }
}
