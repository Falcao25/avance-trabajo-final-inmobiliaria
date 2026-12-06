package com.inmobiliaria.bean;

import com.inmobiliaria.dao.PropiedadDAO;
import com.inmobiliaria.model.Propiedad;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Inventario administrativo de propiedades. */
@Named("propiedadListaBean")
@ViewScoped
public class PropiedadListaBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(PropiedadListaBean.class.getName());
    private List<Propiedad> propiedades = Collections.emptyList();
    private boolean errorCarga;
    private Propiedad propiedadParaEliminar;

    @PostConstruct
    public void inicializar() {
        cargar();
    }

    public void recargar() {
        cancelarEliminacion();
        cargar();
    }

    public void solicitarEliminacion(Propiedad propiedad) {
        propiedadParaEliminar = propiedad;
    }

    public void cancelarEliminacion() {
        propiedadParaEliminar = null;
    }

    public String confirmarEliminacion() {
        if (propiedadParaEliminar == null) {
            return null;
        }

        FacesContext contexto = FacesContext.getCurrentInstance();
        try {
            boolean eliminada = new PropiedadDAO().eliminar(propiedadParaEliminar.getId());
            contexto.addMessage(null, new FacesMessage(
                    eliminada ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_WARN,
                    eliminada ? "Propiedad eliminada correctamente." : "La propiedad ya no está disponible.",
                    null));
            cancelarEliminacion();
            contexto.getExternalContext().getFlash().setKeepMessages(true);
            return "/admin/propiedades-jsf?faces-redirect=true";
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            LOGGER.log(Level.SEVERE, "No se pudo eliminar la propiedad " + propiedadParaEliminar.getId(), e);
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No se pudo eliminar la propiedad. Intenta nuevamente.", null));
            return null;
        }
    }

    private void cargar() {
        try {
            // DAO local: no se serializan conexiones ni objetos de persistencia.
            propiedades = new PropiedadDAO().listar();
            errorCarga = false;
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            propiedades = Collections.emptyList();
            errorCarga = true;
            LOGGER.log(Level.SEVERE, "No se pudo cargar el listado administrativo de propiedades", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "No se pudo cargar el listado de propiedades.",
                    "La fuente de datos no esta disponible. Intenta actualizar en unos momentos."));
        }
    }

    public List<Propiedad> getPropiedades() {
        return propiedades;
    }

    public Propiedad getPropiedadParaEliminar() {
        return propiedadParaEliminar;
    }

    public int getCantidad() {
        return propiedades.size();
    }

    public boolean isErrorCarga() {
        return errorCarga;
    }

    public boolean isVacio() {
        return !errorCarga && propiedades.isEmpty();
    }
}
