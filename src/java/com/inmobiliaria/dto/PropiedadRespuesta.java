package com.inmobiliaria.dto;

import com.inmobiliaria.model.Propiedad;
import java.math.BigDecimal;

public record PropiedadRespuesta(int id, String titulo, String descripcion, String tipo, String tipoOperacion,
        BigDecimal precio, String ubicacion, String direccion, int habitaciones, int banos,
        double area, String estado, boolean destacada) {

    public static PropiedadRespuesta desde(Propiedad p) {
        return new PropiedadRespuesta(p.getId(), p.getTitulo(), p.getDescripcion(), p.getTipo(), p.getTipoOperacion(),
                p.getPrecio(), p.getUbicacion(), p.getDireccion(), p.getHabitaciones(), p.getBanos(),
                p.getArea(), p.getEstado(), p.isDestacada());
    }
}
