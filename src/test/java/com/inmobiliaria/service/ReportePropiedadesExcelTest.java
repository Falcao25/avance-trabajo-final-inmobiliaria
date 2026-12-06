package com.inmobiliaria.service;

import com.inmobiliaria.model.Propiedad;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportePropiedadesExcelTest {

    @Test
    void exportaFiltrosTotalesYDetalleConTiposDeCelda() throws IOException {
        Propiedad propiedad = new Propiedad();
        propiedad.setId(7);
        propiedad.setTitulo("=1+1");
        propiedad.setTipo("CASA");
        propiedad.setUbicacion("Lima");
        propiedad.setTipoOperacion("VENTA");
        propiedad.setEstado("DISPONIBLE");
        propiedad.setPrecio(new BigDecimal("45999.25"));
        propiedad.setArea(75.50);
        ReportePropiedades reporte = new ReportePropiedades("DISPONIBLE", "VENTA",
                List.of(new ReportePropiedades.Grupo("DISPONIBLE", "VENTA", 1)), List.of(propiedad));

        try (var libro = abrir(reporte)) {
            var resumen = libro.getSheet("Resumen");
            assertEquals("DISPONIBLE", resumen.getRow(0).getCell(1).getStringCellValue());
            assertEquals("VENTA", resumen.getRow(1).getCell(1).getStringCellValue());
            assertEquals(1, resumen.getRow(2).getCell(1).getNumericCellValue());
            assertEquals(1, resumen.getRow(5).getCell(2).getNumericCellValue());

            var detalle = libro.getSheet("Detalle").getRow(1);
            assertEquals(7, detalle.getCell(0).getNumericCellValue());
            assertEquals(CellType.STRING, detalle.getCell(1).getCellType());
            assertEquals("=1+1", detalle.getCell(1).getStringCellValue());
            assertEquals(45999.25, detalle.getCell(6).getNumericCellValue());
            assertEquals(75.50, detalle.getCell(7).getNumericCellValue());
        }
    }

    @Test
    void unReporteVacioConservaLosEncabezados() throws IOException {
        try (var libro = abrir(new ReportePropiedades("", "", List.of(), List.of()))) {
            assertEquals(0, libro.getSheet("Resumen").getRow(2).getCell(1).getNumericCellValue());
            assertEquals(1, libro.getSheet("Detalle").getPhysicalNumberOfRows());
            assertEquals("Título", libro.getSheet("Detalle").getRow(0).getCell(1).getStringCellValue());
        }
    }

    private XSSFWorkbook abrir(ReportePropiedades reporte) throws IOException {
        var salida = new ByteArrayOutputStream();
        new ReportePropiedadesExcel().escribir(reporte, salida);
        return new XSSFWorkbook(new ByteArrayInputStream(salida.toByteArray()));
    }
}
