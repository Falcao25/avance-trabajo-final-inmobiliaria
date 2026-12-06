package com.inmobiliaria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "propiedades")
public class Propiedad implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, length = 180)
    private String titulo;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;
    @Column(nullable = false, length = 160)
    private String ubicacion;
    @Column(name = "tipo_operacion", nullable = false)
    private String tipoOperacion;
    @Column(name = "tipo_propiedad", nullable = false)
    private String tipo;
    @Column(length = 220)
    private String direccion;
    @Column(nullable = false)
    private double area;
    @Column(nullable = false)
    private int habitaciones;
    @Column(name = "banios", nullable = false)
    private int banos;
    @Column(name = "imagen")
    private String imagenPrincipal;
    @Column(nullable = false)
    private String estado;
    @Column(nullable = false)
    private boolean destacada;
    @Column(name = "fecha_publicacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaPublicacion;
    @Transient
    private final List<String> imagenes = new ArrayList<>();
    @Transient
    private final List<String> caracteristicas = new ArrayList<>();

    public Propiedad() {
    }

    public Propiedad(int id, String titulo, BigDecimal precio, String ubicacion, String tipoOperacion, String tipo,
            double area, int habitaciones, int banos, String descripcion, String imagenPrincipal,
            List<String> imagenes, List<String> caracteristicas) {
        this.id = id;
        this.titulo = titulo;
        this.precio = precio;
        this.ubicacion = ubicacion;
        this.tipoOperacion = tipoOperacion;
        this.tipo = tipo;
        this.area = area;
        this.habitaciones = habitaciones;
        this.banos = banos;
        this.descripcion = descripcion;
        this.imagenPrincipal = imagenPrincipal;
        if (imagenes != null) {
            this.imagenes.addAll(imagenes);
        }
        if (caracteristicas != null) {
            this.caracteristicas.addAll(caracteristicas);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getBanos() {
        return banos;
    }

    public void setBanos(int banos) {
        this.banos = banos;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenPrincipal() {
        return imagenPrincipal;
    }

    public void setImagenPrincipal(String imagenPrincipal) {
        this.imagenPrincipal = imagenPrincipal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isDestacada() {
        return destacada;
    }

    public void setDestacada(boolean destacada) {
        this.destacada = destacada;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public List<String> getImagenes() {
        return imagenes;
    }

    public List<String> getCaracteristicas() {
        return caracteristicas;
    }
}
