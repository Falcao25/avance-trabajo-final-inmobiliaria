package com.inmobiliaria.filter;

import com.inmobiliaria.security.SesionUsuario;
import com.inmobiliaria.util.RespuestaJson;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

/** Comparte la sesion de LoginServlet y protege JSP, Facelets y Servlets admin. */
@WebFilter(urlPatterns = {"/admin", "/admin/*"},
        dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class AdminSessionFilter implements Filter {

    private static final Set<String> CONSULTAS_ASESOR = Set.of(
            "/admin", "/admin/dashboard", "/admin/dashboard.jsp",
            "/admin/propiedades-jsf.xhtml", "/admin/propiedades-rest.jsp",
            "/admin/api/propiedades", "/admin/clientes", "/admin/clientes.jsp");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setHeader("Cache-Control", "no-store");
        boolean api = "/admin/api/propiedades".equals(httpRequest.getServletPath());
        HttpSession session = httpRequest.getSession(false);
        Object usuario = session == null ? null : session.getAttribute(SesionUsuario.ATRIBUTO);
        if (!(usuario instanceof SesionUsuario acceso)) {
            if (api) {
                RespuestaJson.error(httpResponse, HttpServletResponse.SC_UNAUTHORIZED, "Inicia sesión para continuar.");
            } else {
                httpResponse.sendRedirect(httpResponse.encodeRedirectURL(httpRequest.getContextPath() + "/login"));
            }
            return;
        }
        String metodo = httpRequest.getMethod();
        boolean consulta = "GET".equals(metodo) || "HEAD".equals(metodo);
        if (!acceso.administrador() && (!acceso.asesor() || !consulta
                || !CONSULTAS_ASESOR.contains(httpRequest.getServletPath()))) {
            if (api) {
                RespuestaJson.error(httpResponse, HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para esta operación.");
            } else {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }
        request.setAttribute("esAdministrador", acceso.administrador());
        if (acceso.administrador()) {
            request.setAttribute("tokenCsrf", acceso.tokenCsrf());
        }
        chain.doFilter(request, response);
    }
}
