package com.inmobiliaria.controller;

import com.google.gson.JsonParseException;
import com.inmobiliaria.dto.PropiedadEntrada;
import com.inmobiliaria.dto.PropiedadRespuesta;
import com.inmobiliaria.model.Propiedad;
import com.inmobiliaria.service.PropiedadService;
import com.inmobiliaria.util.RespuestaJson;
import com.inmobiliaria.validation.PropiedadValidacion;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/admin/api/propiedades/*")
public class PropiedadesApiServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(PropiedadesApiServlet.class);
    private static final int LIMITE_JSON = 512 * 1024;
    private final PropiedadService servicio = new PropiedadService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (esColeccion(request)) {
                RespuestaJson.enviar(response, HttpServletResponse.SC_OK,
                        servicio.listar().stream().map(PropiedadRespuesta::desde).toList());
                return;
            }
            Propiedad propiedad = servicio.buscar(id(request));
            if (propiedad == null) {
                noEncontrada(response);
            } else {
                RespuestaJson.enviar(response, HttpServletResponse.SC_OK, PropiedadRespuesta.desde(propiedad));
            }
        } catch (IllegalArgumentException e) {
            RespuestaJson.error(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            errorPersistencia(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        guardar(request, response, false);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        guardar(request, response, true);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean editar) throws IOException {
        if (!tokenValido(request)) {
            RespuestaJson.error(response, HttpServletResponse.SC_FORBIDDEN,
                    "La autorización del formulario expiró. Recarga la página.");
            return;
        }
        if (esColeccion(request) == editar) {
            response.setHeader("Allow", editar ? "GET, HEAD, POST, OPTIONS" : "GET, HEAD, PUT, OPTIONS");
            RespuestaJson.error(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    editar ? "Para editar indica el identificador en la URL." : "Envía el registro a la colección.");
            return;
        }

        String contenido = request.getContentType();
        if (contenido == null || !"application/json".equalsIgnoreCase(contenido.split(";", 2)[0].trim())) {
            RespuestaJson.error(response, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Usa application/json.");
            return;
        }
        byte[] cuerpo = request.getInputStream().readNBytes(LIMITE_JSON + 1);
        if (cuerpo.length > LIMITE_JSON) {
            RespuestaJson.error(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "El JSON supera el tamaño permitido.");
            return;
        }

        try {
            int identificador = editar ? id(request) : 0;
            String json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(cuerpo)).toString();
            PropiedadEntrada entrada = RespuestaJson.GSON.fromJson(json, PropiedadEntrada.class);
            if (entrada == null) {
                throw new IllegalArgumentException("Envía los datos de la propiedad.");
            }
            Propiedad propiedad = entrada.aModelo();
            if (editar) {
                propiedad.setId(identificador);
                if (!servicio.actualizar(propiedad)) {
                    noEncontrada(response);
                    return;
                }
                LOGGER.info("Propiedad {} actualizada por la API.", identificador);
                RespuestaJson.enviar(response, HttpServletResponse.SC_OK, PropiedadRespuesta.desde(propiedad));
                return;
            }
            servicio.registrar(propiedad);
            LOGGER.info("Propiedad {} registrada por la API.", propiedad.getId());
            response.setHeader("Location", request.getContextPath() + request.getServletPath() + "/" + propiedad.getId());
            RespuestaJson.enviar(response, HttpServletResponse.SC_CREATED, PropiedadRespuesta.desde(propiedad));
        } catch (CharacterCodingException | JsonParseException e) {
            RespuestaJson.error(response, HttpServletResponse.SC_BAD_REQUEST, "El JSON de la propiedad no es válido.");
        } catch (IllegalArgumentException e) {
            RespuestaJson.error(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException | ExceptionInInitializerError | NoClassDefFoundError e) {
            errorPersistencia(response, e);
        }
    }

    private boolean esColeccion(HttpServletRequest request) {
        return request.getPathInfo() == null || "/".equals(request.getPathInfo());
    }

    private int id(HttpServletRequest request) {
        return PropiedadValidacion.idPositivo(request.getPathInfo().substring(1));
    }

    private boolean tokenValido(HttpServletRequest request) {
        String recibido = request.getHeader("X-CSRF-Token");
        String esperado = (String) request.getAttribute("tokenCsrf");
        return recibido != null && esperado != null && MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8), recibido.getBytes(StandardCharsets.UTF_8));
    }

    private void noEncontrada(HttpServletResponse response) throws IOException {
        RespuestaJson.error(response, HttpServletResponse.SC_NOT_FOUND, "La propiedad no existe.");
    }

    private void errorPersistencia(HttpServletResponse response, Throwable error) throws IOException {
        LOGGER.error("No se completó la operación de propiedades.", error);
        RespuestaJson.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo completar la operación.");
    }
}
