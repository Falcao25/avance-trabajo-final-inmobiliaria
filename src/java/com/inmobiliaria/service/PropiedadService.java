package com.inmobiliaria.service;

import com.inmobiliaria.dao.PropiedadDAO;
import com.inmobiliaria.model.Propiedad;
import com.inmobiliaria.validation.PropiedadValidacion;
import java.sql.SQLException;
import java.util.List;

public class PropiedadService {

    private final PropiedadDAO dao = new PropiedadDAO();

    public List<Propiedad> listar() throws SQLException {
        return dao.listar();
    }

    public Propiedad buscar(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public void registrar(Propiedad propiedad) throws SQLException {
        validar(propiedad);
        int id = dao.guardar(propiedad);
        if (id <= 0) {
            throw new SQLException("No se obtuvo el identificador de la propiedad.");
        }
        propiedad.setId(id);
    }

    public boolean actualizar(Propiedad propiedad) throws SQLException {
        validar(propiedad);
        return dao.actualizarSinCambiarImagen(propiedad);
    }

    private void validar(Propiedad propiedad) {
        List<String> errores = PropiedadValidacion.validar(propiedad);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errores));
        }
        PropiedadValidacion.normalizar(propiedad);
    }
}
