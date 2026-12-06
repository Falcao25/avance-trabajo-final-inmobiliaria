package com.inmobiliaria.dto;

import com.inmobiliaria.model.Propiedad;
import java.math.BigDecimal;

public record PropiedadEntrada(String titulo, String descripcion, String tipo, String tipoOperacion,
        BigDecimal precio, String ubicacion, String direccion, Integer habitaciones,
        Integer banos, Double area, String estado, boolean destacada) {

    public Propiedad aModelo() {
        if (precio != null && (precio.scale() < -100 || precio.scale() > 100)) {
            throw new IllegalArgumentException("El precio tiene un exponente fuera del rango permitido.");
        }
        Propiedad propiedad = new Propiedad();
        propiedad.setTitulo(titulo);
        propiedad.setDescripcion(descripcion);
        propiedad.setTipo(tipo);
        propiedad.setTipoOperacion(tipoOperacion);
        propiedad.setPrecio(precio);
        propiedad.setUbicacion(ubicacion);
        propiedad.setDireccion(direccion);
        propiedad.setHabitaciones(habitaciones == null ? 0 : habitaciones);
        propiedad.setBanos(banos == null ? 0 : banos);
        propiedad.setArea(area == null ? Double.NaN : area);
        propiedad.setEstado(estado);
        propiedad.setDestacada(destacada);
        return propiedad;
    }
}
