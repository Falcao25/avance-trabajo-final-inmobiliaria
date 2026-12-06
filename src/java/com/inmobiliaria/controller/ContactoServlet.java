package com.inmobiliaria.controller;

import com.inmobiliaria.dao.ContactoDAO;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

import com.inmobiliaria.model.Contacto;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(urlPatterns = {"/contacto"})
public class ContactoServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactoServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        var session = request.getSession(false);
        if (session != null) {
            request.setAttribute("mensajeExito", session.getAttribute("mensajeContacto"));
            session.removeAttribute("mensajeContacto");
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("/contacto.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Contacto contacto = new Contacto();
        contacto.setNombre(StringUtils.trimToEmpty(request.getParameter("nombre")));
        contacto.setCorreo(StringUtils.trimToEmpty(request.getParameter("correo")));
        contacto.setTelefono(StringUtils.trimToEmpty(request.getParameter("telefono")));
        contacto.setMensaje(StringUtils.trimToEmpty(request.getParameter("mensaje")));
        contacto.setFecha(LocalDateTime.now());

        request.setAttribute("contacto", contacto);
        boolean valido = !contacto.getNombre().isBlank() && contacto.getNombre().codePointCount(0, contacto.getNombre().length()) <= 120
                && contacto.getCorreo().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") && contacto.getCorreo().length() <= 160
                && contacto.getTelefono().length() <= 30 && !contacto.getMensaje().isBlank()
                && contacto.getMensaje().getBytes(StandardCharsets.UTF_8).length <= 65535;
        if (!valido) {
            request.setAttribute("errorContacto", "Completa nombre, correo válido y mensaje, respetando las longitudes permitidas.");
        } else {
            try {
                int id = new ContactoDAO().guardar(contacto);
                if (id <= 0) throw new SQLException("No se obtuvo el ID del contacto.");
                LOGGER.info("Mensaje de contacto {} registrado.", id);
                request.getSession(true).setAttribute("mensajeContacto", "Gracias por escribirnos. Tu mensaje fue guardado correctamente.");
                response.sendRedirect(request.getContextPath() + "/contacto");
                return;
            } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
                LOGGER.error("No se pudo guardar el contacto en MySQL.", e);
                request.setAttribute("errorContacto", "No se pudo guardar el mensaje. Conservamos tus datos para que puedas intentarlo nuevamente.");
            }
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("/contacto.jsp");
        dispatcher.forward(request, response);
    }
}
