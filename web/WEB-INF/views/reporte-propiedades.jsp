<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="com.inmobiliaria.model.Propiedad,com.inmobiliaria.service.ReportePropiedades,com.inmobiliaria.util.Html,com.inmobiliaria.validation.PropiedadValidacion,java.text.NumberFormat,java.util.Locale" %>
<%
    request.setAttribute("adminTitle", "Reporte de propiedades");
    request.setAttribute("adminSubtitle", "Consulta el inventario por estado y operación.");
    request.setAttribute("adminActive", "/admin/reportes/propiedades");
    ReportePropiedades reporte = (ReportePropiedades) request.getAttribute("reporte");
    String ruta = request.getContextPath() + "/admin/reportes/propiedades";
    String descarga = ruta + "/excel?estado=" + reporte.estado() + "&operacion=" + reporte.operacion();
    NumberFormat numero = NumberFormat.getNumberInstance(Locale.US);
    numero.setMinimumFractionDigits(2);
    numero.setMaximumFractionDigits(2);
%>
<jsp:include page="/WEB-INF/components/admin-shell-start.jsp" />

<section class="admin-panel">
    <form class="admin-form" method="get" action="<%= Html.escapar(ruta) %>" aria-label="Filtros del reporte">
        <label class="admin-field">
            Estado
            <select name="estado">
                <option value="">Todos</option>
                <% for (String estado : PropiedadValidacion.ESTADOS) { %>
                <option value="<%= estado %>"<%= estado.equals(reporte.estado()) ? " selected" : "" %>><%= estado %></option>
                <% } %>
            </select>
        </label>
        <label class="admin-field">
            Operación
            <select name="operacion">
                <option value="">Todas</option>
                <% for (String operacion : PropiedadValidacion.OPERACIONES) { %>
                <option value="<%= operacion %>"<%= operacion.equals(reporte.operacion()) ? " selected" : "" %>><%= operacion %></option>
                <% } %>
            </select>
        </label>
        <div class="admin-form-actions">
            <button class="admin-btn admin-btn-primary" type="submit">Aplicar filtros</button>
            <a class="admin-btn admin-btn-secondary" href="<%= Html.escapar(ruta) %>">Limpiar</a>
        </div>
    </form>
</section>

<section class="admin-panel">
    <div class="admin-panel-header">
        <div>
            <h2>Resumen del inventario</h2>
            <p>Propiedades encontradas: <strong id="total-reporte"><%= reporte.detalle().size() %></strong></p>
        </div>
        <a class="admin-btn admin-btn-secondary" href="<%= Html.escapar(descarga) %>">Descargar Excel</a>
    </div>
    <% if (reporte.detalle().isEmpty()) { %>
    <p class="admin-note">No hay propiedades que coincidan con los filtros.</p>
    <% } else { %>
    <div class="admin-table-wrap">
        <table class="admin-table" id="resumen-propiedades" aria-label="Resumen por estado y operación">
            <thead><tr><th scope="col">Estado</th><th scope="col">Operación</th><th scope="col">Cantidad</th></tr></thead>
            <tbody>
                <% for (ReportePropiedades.Grupo grupo : reporte.resumen()) { %>
                <tr>
                    <td><%= Html.escapar(grupo.estado()) %></td>
                    <td><%= Html.escapar(grupo.operacion()) %></td>
                    <td><%= grupo.cantidad() %></td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</section>

<% if (!reporte.detalle().isEmpty()) { %>
<section class="admin-panel">
    <h2>Detalle de propiedades</h2>
    <div class="admin-table-wrap">
        <table class="admin-table" id="detalle-reporte" aria-label="Detalle de propiedades">
            <thead><tr><th scope="col">ID</th><th scope="col">Título</th><th scope="col">Tipo</th><th scope="col">Ubicación</th>
                <th scope="col">Operación</th><th scope="col">Estado</th><th scope="col">Precio (USD)</th><th scope="col">Área (m²)</th>
            </tr></thead>
            <tbody>
                <% for (Propiedad propiedad : reporte.detalle()) { %>
                <tr>
                    <td><%= propiedad.getId() %></td>
                    <td><%= Html.escapar(propiedad.getTitulo()) %></td>
                    <td><%= Html.escapar(propiedad.getTipo()) %></td>
                    <td><%= Html.escapar(propiedad.getUbicacion()) %></td>
                    <td><%= Html.escapar(propiedad.getTipoOperacion()) %></td>
                    <td><%= Html.escapar(propiedad.getEstado()) %></td>
                    <td><%= numero.format(propiedad.getPrecio()) %></td>
                    <td><%= numero.format(propiedad.getArea()) %></td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</section>
<% } %>
<jsp:include page="/WEB-INF/components/admin-shell-end.jsp" />
