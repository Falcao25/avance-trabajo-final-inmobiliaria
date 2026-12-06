package com.inmobiliaria.dao;

import com.inmobiliaria.config.Persistencia;
import com.inmobiliaria.model.Propiedad;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Function;

public class PropiedadDAO {

    public List<Propiedad> listar() throws SQLException {
        List<Propiedad> propiedades = consultar(em -> em
                .createQuery("SELECT p FROM Propiedad p ORDER BY p.id DESC", Propiedad.class)
                .getResultList());
        propiedades.forEach(this::completarImagen);
        return propiedades;
    }

    public List<Propiedad> listarParaReporte(String estado, String operacion) throws SQLException {
        return consultar(em -> em.createQuery("""
                SELECT p FROM Propiedad p
                WHERE (:estado = '' OR p.estado = :estado)
                  AND (:operacion = '' OR p.tipoOperacion = :operacion)
                ORDER BY p.id DESC
                """, Propiedad.class)
                .setParameter("estado", estado)
                .setParameter("operacion", operacion)
                .getResultList());
    }

    public Propiedad buscarPorId(int id) throws SQLException {
        Propiedad propiedad = consultar(em -> em.find(Propiedad.class, id));
        if (propiedad != null) {
            completarImagen(propiedad);
        }
        return propiedad;
    }

    public int guardar(Propiedad propiedad) throws SQLException {
        return escribir(em -> {
            Propiedad nueva = new Propiedad();
            copiarDatos(propiedad, nueva);
            nueva.setImagenPrincipal(propiedad.getImagenPrincipal());
            completarImagen(nueva);
            em.persist(nueva);
            return nueva.getId();
        });
    }

    public boolean actualizar(Propiedad propiedad) throws SQLException {
        return actualizar(propiedad, true);
    }

    public boolean actualizarSinCambiarImagen(Propiedad propiedad) throws SQLException {
        return actualizar(propiedad, false);
    }

    private boolean actualizar(Propiedad propiedad, boolean incluirImagen) throws SQLException {
        return escribir(em -> {
            // Bloquea la fila mientras se copian los datos para preservar la imagen en cambios concurrentes.
            Propiedad actual = em.find(Propiedad.class, propiedad.getId(), LockModeType.PESSIMISTIC_WRITE);
            if (actual == null) {
                return false;
            }
            copiarDatos(propiedad, actual);
            if (incluirImagen) {
                actual.setImagenPrincipal(propiedad.getImagenPrincipal());
                completarImagen(actual);
            }
            return true;
        });
    }

    public boolean eliminar(int id) throws SQLException {
        return escribir(em -> {
            Propiedad propiedad = em.find(Propiedad.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (propiedad == null) {
                return false;
            }
            em.remove(propiedad);
            return true;
        });
    }

    private <T> T consultar(Function<EntityManager, T> operacion) throws SQLException {
        try (EntityManager em = Persistencia.abrir()) {
            return operacion.apply(em);
        } catch (PersistenceException e) {
            throw new SQLException("No se pudieron consultar las propiedades.", e);
        }
    }

    private <T> T escribir(Function<EntityManager, T> operacion) throws SQLException {
        try (EntityManager em = Persistencia.abrir()) {
            var transaccion = em.getTransaction();
            transaccion.begin();
            try {
                T resultado = operacion.apply(em);
                transaccion.commit();
                return resultado;
            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    try {
                        transaccion.rollback();
                    } catch (RuntimeException falloRollback) {
                        e.addSuppressed(falloRollback);
                    }
                }
                throw e;
            }
        } catch (PersistenceException e) {
            throw new SQLException("No se pudo guardar el cambio en propiedades.", e);
        }
    }

    private void copiarDatos(Propiedad origen, Propiedad destino) {
        destino.setTitulo(origen.getTitulo());
        destino.setDescripcion(origen.getDescripcion());
        destino.setTipo(origen.getTipo());
        destino.setTipoOperacion(origen.getTipoOperacion());
        destino.setPrecio(origen.getPrecio() != null ? origen.getPrecio() : BigDecimal.ZERO);
        destino.setUbicacion(origen.getUbicacion());
        destino.setDireccion(origen.getDireccion());
        destino.setHabitaciones(origen.getHabitaciones());
        destino.setBanos(origen.getBanos());
        destino.setArea(origen.getArea());
        destino.setEstado(origen.getEstado() == null ? "DISPONIBLE" : origen.getEstado());
        destino.setDestacada(origen.isDestacada());
    }

    private void completarImagen(Propiedad propiedad) {
        String imagen = propiedad.getImagenPrincipal();
        if (imagen == null || imagen.isBlank()) {
            propiedad.setImagenPrincipal(imagenPorDefecto(propiedad.getTipo()));
        }
    }

    private String imagenPorDefecto(String tipo) {
        if ("DEPARTAMENTO".equalsIgnoreCase(tipo) || "OFICINA".equalsIgnoreCase(tipo)) {
            return "/img/propiedades/propiedad-departamento.png";
        }
        if ("TERRENO".equalsIgnoreCase(tipo) || "LOCAL".equalsIgnoreCase(tipo)) {
            return "/img/propiedades/propiedad-terreno.png";
        }
        return "/img/propiedades/propiedad-casa.png";
    }
}
