package com.inmobiliaria.service;

import com.inmobiliaria.model.Propiedad;
import java.io.IOException;
import java.io.OutputStream;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ReportePropiedadesExcel {

    public void escribir(ReportePropiedades reporte, OutputStream salida) throws IOException {
        try (var libro = new XSSFWorkbook()) {
            CellStyle encabezado = libro.createCellStyle();
            encabezado.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            encabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            var fuente = libro.createFont();
            fuente.setBold(true);
            fuente.setColor(IndexedColors.WHITE.getIndex());
            encabezado.setFont(fuente);

            CellStyle decimal = libro.createCellStyle();
            decimal.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
            escribirResumen(libro.createSheet("Resumen"), reporte, encabezado);
            escribirDetalle(libro.createSheet("Detalle"), reporte, encabezado, decimal);
            libro.write(salida);
        }
    }

    private void escribirResumen(Sheet hoja, ReportePropiedades reporte, CellStyle encabezado) {
        filaTexto(hoja.createRow(0), "Estado", reporte.estado().isEmpty() ? "Todos" : reporte.estado());
        filaTexto(hoja.createRow(1), "Operación", reporte.operacion().isEmpty() ? "Todas" : reporte.operacion());
        filaTexto(hoja.createRow(2), "Total de propiedades");
        hoja.getRow(2).createCell(1).setCellValue(reporte.detalle().size());
        encabezados(hoja.createRow(4), encabezado, "Estado", "Operación", "Cantidad");
        int siguiente = 5;
        for (ReportePropiedades.Grupo grupo : reporte.resumen()) {
            Row fila = hoja.createRow(siguiente++);
            filaTexto(fila, grupo.estado(), grupo.operacion());
            fila.createCell(2).setCellValue(grupo.cantidad());
        }
        anchos(hoja, 24, 22, 16);
        hoja.createFreezePane(0, 5);
    }

    private void escribirDetalle(Sheet hoja, ReportePropiedades reporte, CellStyle encabezado, CellStyle decimal) {
        encabezados(hoja.createRow(0), encabezado, "ID", "Título", "Tipo", "Ubicación", "Operación",
                "Estado", "Precio (USD)", "Área (m²)");
        int siguiente = 1;
        for (Propiedad propiedad : reporte.detalle()) {
            Row fila = hoja.createRow(siguiente++);
            fila.createCell(0).setCellValue(propiedad.getId());
            fila.createCell(1).setCellValue(propiedad.getTitulo());
            fila.createCell(2).setCellValue(propiedad.getTipo());
            fila.createCell(3).setCellValue(propiedad.getUbicacion());
            fila.createCell(4).setCellValue(propiedad.getTipoOperacion());
            fila.createCell(5).setCellValue(propiedad.getEstado());
            var precio = fila.createCell(6);
            precio.setCellValue(propiedad.getPrecio().doubleValue());
            precio.setCellStyle(decimal);
            var area = fila.createCell(7);
            area.setCellValue(propiedad.getArea());
            area.setCellStyle(decimal);
        }
        anchos(hoja, 12, 40, 22, 30, 18, 20, 19, 15);
        hoja.createFreezePane(0, 1);
        hoja.setAutoFilter(new CellRangeAddress(0, siguiente - 1, 0, 7));
    }

    private void encabezados(Row fila, CellStyle estilo, String... valores) {
        filaTexto(fila, valores);
        for (var celda : fila) {
            celda.setCellStyle(estilo);
        }
    }

    private void filaTexto(Row fila, String... valores) {
        for (int i = 0; i < valores.length; i++) {
            fila.createCell(i).setCellValue(valores[i]);
        }
    }

    private void anchos(Sheet hoja, int... caracteres) {
        for (int i = 0; i < caracteres.length; i++) {
            hoja.setColumnWidth(i, caracteres[i] * 256);
        }
    }
}
