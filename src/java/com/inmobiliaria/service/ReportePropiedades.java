package com.inmobiliaria.service;

import com.inmobiliaria.model.Propiedad;
import java.util.List;

public record ReportePropiedades(String estado, String operacion, List<Grupo> resumen, List<Propiedad> detalle) {

    public record Grupo(String estado, String operacion, long cantidad) {
    }
}
