<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="com.inmobiliaria.validation.PropiedadValidacion" %>
<%
    request.setAttribute("adminTitle", "Registro y consulta de propiedades");
    request.setAttribute("adminSubtitle", "Consulta el inventario y, según tu rol, registra o edita propiedades.");
    request.setAttribute("adminActive", "/admin/propiedades-rest");
    boolean puedeEditar = Boolean.TRUE.equals(request.getAttribute("esAdministrador"));
%>
<jsp:include page="/WEB-INF/components/admin-shell-start.jsp" />

<section class="admin-panel" id="inventario-rest"
         data-api="${pageContext.request.contextPath}/admin/api/propiedades"
         data-token="${requestScope.tokenCsrf}">
    <div class="admin-panel-header">
        <h2>Inventario</h2>
        <div class="admin-actions">
            <button id="recargar-rest" class="admin-btn admin-btn-secondary" type="button">Actualizar listado</button>
            <a class="admin-btn admin-btn-secondary" href="${pageContext.request.contextPath}/admin/propiedades-jsf.xhtml">Volver al listado JSF</a>
        </div>
    </div>
    <p id="estado-rest" role="status" aria-live="polite"></p>
    <p id="error-rest" class="admin-error" role="alert" hidden></p>
    <noscript><p>Activa JavaScript para consultar o editar desde esta pantalla.</p></noscript>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <caption>Propiedades registradas</caption>
            <thead><tr><th>Título</th><th>Tipo</th><th>Ubicación</th><th>Precio ($)</th><th>Estado</th>
                <% if (puedeEditar) { %><th>Acciones</th><% } %>
            </tr></thead>
            <tbody id="filas-rest"></tbody>
        </table>
    </div>

    <% if (puedeEditar) { %>
    <h2 id="titulo-formulario-rest">Registrar propiedad</h2>
    <form id="formulario-rest" class="admin-form" aria-labelledby="titulo-formulario-rest" method="post">
        <label class="admin-field">Título <input name="titulo" maxlength="180" required></label>
        <label class="admin-field">Ubicación <input name="ubicacion" maxlength="160" required></label>
        <label class="admin-field">Precio ($) <input name="precio" type="number" min="0" max="9999999999.99" step="0.01" required></label>
        <label class="admin-field">Área (m²) <input name="area" type="number" min="0" max="99999999.99" step="0.01" required></label>
        <label class="admin-field">Tipo
            <select name="tipo">
                <% for (String tipo : PropiedadValidacion.TIPOS) { %>
                <option value="<%= tipo %>"><%= tipo %></option>
                <% } %>
            </select>
        </label>
        <label class="admin-field">Operación
            <select name="tipoOperacion">
                <% for (String operacion : PropiedadValidacion.OPERACIONES) { %>
                <option value="<%= operacion %>"><%= operacion %></option>
                <% } %>
            </select>
        </label>
        <label class="admin-field">Estado
            <select name="estado">
                <% for (String estado : PropiedadValidacion.ESTADOS) { %>
                <option value="<%= estado %>"><%= estado %></option>
                <% } %>
            </select>
        </label>
        <label class="admin-field">Dirección <input name="direccion" maxlength="220"></label>
        <label class="admin-field">Habitaciones <input name="habitaciones" type="number" min="0" max="2147483647" step="1"></label>
        <label class="admin-field">Baños <input name="banos" type="number" min="0" max="2147483647" step="1"></label>
        <label class="admin-field">Descripción <textarea name="descripcion" rows="4" maxlength="65535"></textarea></label>
        <label><input name="destacada" type="checkbox"> Mostrar como destacada</label>
        <div class="admin-form-actions">
            <button id="guardar-rest" class="admin-btn admin-btn-primary" type="submit" disabled>Registrar propiedad</button>
            <button id="cancelar-rest" class="admin-btn admin-btn-secondary" type="button" hidden>Cancelar edición</button>
        </div>
    </form>
    <% } %>
</section>

<script src="${pageContext.request.contextPath}/webjars/jquery/3.7.1/jquery.min.js" defer></script>
<script src="${pageContext.request.contextPath}/js/propiedades-rest.js" defer></script>
<jsp:include page="/WEB-INF/components/admin-shell-end.jsp" />
