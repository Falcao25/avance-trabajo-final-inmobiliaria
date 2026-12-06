package com.inmobiliaria.service;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.inmobiliaria.dao.PropiedadDAO;
import com.inmobiliaria.model.Propiedad;
import com.inmobiliaria.validation.PropiedadValidacion;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class ReportePropiedadesService {

    private final PropiedadDAO dao = new PropiedadDAO();

    public ReportePropiedades generar(String estado, String operacion) throws SQLException {
        String estadoValido = validarFiltro(estado, PropiedadValidacion.ESTADOS, "estado");
        String operacionValida = validarFiltro(operacion, PropiedadValidacion.OPERACIONES, "operación");
        List<Propiedad> detalle = dao.listarParaReporte(estadoValido, operacionValida);
        Table<String, String, Long> cantidades = HashBasedTable.create();
        for (Propiedad propiedad : detalle) {
            cantidades.row(propiedad.getEstado()).merge(propiedad.getTipoOperacion(), 1L, Long::sum);
        }
        List<ReportePropiedades.Grupo> resumen = cantidades.cellSet().stream()
                .map(celda -> new ReportePropiedades.Grupo(celda.getRowKey(), celda.getColumnKey(), celda.getValue()))
                .sorted(Comparator.comparing(ReportePropiedades.Grupo::estado)
                        .thenComparing(ReportePropiedades.Grupo::operacion))
                .toList();
        return new ReportePropiedades(estadoValido, operacionValida, resumen, List.copyOf(detalle));
    }

    private String validarFiltro(String valor, List<String> opciones, String campo) {
        String filtro = PropiedadValidacion.texto(valor);
        if (!filtro.isEmpty() && !opciones.contains(filtro)) {
            throw new IllegalArgumentException("El filtro de " + campo + " no es válido.");
        }
        return filtro;
    }
}
