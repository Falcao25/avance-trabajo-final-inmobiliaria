package com.inmobiliaria.controller;

import com.inmobiliaria.service.ReportePropiedades;
import com.inmobiliaria.service.ReportePropiedadesExcel;
import com.inmobiliaria.service.ReportePropiedadesService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(urlPatterns = {"/admin/reportes/propiedades", "/admin/reportes/propiedades/excel"})
public class ReportePropiedadesServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportePropiedadesServlet.class);
    private final ReportePropiedadesService servicio = new ReportePropiedadesService();
    private final ReportePropiedadesExcel excel = new ReportePropiedadesExcel();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Boolean.TRUE.equals(request.getAttribute("esAdministrador"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        ReportePropiedades reporte;
        try {
            reporte = servicio.generar(request.getParameter("estado"), request.getParameter("operacion"));
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            LOGGER.error("No se pudo generar el reporte de propiedades.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo generar el reporte.");
            return;
        }

        if (request.getServletPath().endsWith("/excel")) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"reporte-propiedades.xlsx\"");
            response.setHeader("X-Content-Type-Options", "nosniff");
            excel.escribir(reporte, response.getOutputStream());
            LOGGER.info("Reporte de propiedades exportado con {} registros.", reporte.detalle().size());
            return;
        }
        request.setAttribute("reporte", reporte);
        request.getRequestDispatcher("/WEB-INF/views/reporte-propiedades.jsp").forward(request, response);
    }
}
