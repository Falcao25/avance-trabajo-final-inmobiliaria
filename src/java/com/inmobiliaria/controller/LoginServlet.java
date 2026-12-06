package com.inmobiliaria.controller;

import com.inmobiliaria.dao.UsuarioDAO;
import com.inmobiliaria.security.SesionUsuario;
import java.sql.SQLException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/logout".equals(request.getServletPath())) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("/login.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String usuario = valor(request.getParameter("usuario"));
        String password = request.getParameter("password");
        try {
            if (!usuario.isBlank() && password != null && !password.isEmpty()) {
                var cuenta = new UsuarioDAO().autenticar(usuario, password);
                if (cuenta != null) {
                    SesionUsuario acceso = new SesionUsuario(cuenta.getCorreo(), cuenta.getRol());
                    if (!acceso.administrador() && !acceso.asesor()) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        return;
                    }
                    HttpSession session = request.getSession(true);
                    request.changeSessionId();
                    session.setAttribute(SesionUsuario.ATRIBUTO, acceso);
                    LOGGER.info("Inicio de sesión autorizado para el rol {}.", acceso.rol());
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                    return;
                }
            }
            request.setAttribute("errorLogin", "Usuario o contraseña incorrectos, o cuenta inactiva.");
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            LOGGER.error("No se pudo comprobar el acceso en MySQL.", e);
            request.setAttribute("errorLogin", "No se pudo iniciar sesión. Intenta nuevamente en unos momentos.");
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("/login.jsp");
        dispatcher.forward(request, response);
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
