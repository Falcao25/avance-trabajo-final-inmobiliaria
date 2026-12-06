package com.inmobiliaria.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public final class RespuestaJson {

    public static final Gson GSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private RespuestaJson() {
    }

    public static void enviar(HttpServletResponse response, int estado, Object contenido) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        GSON.toJson(contenido, response.getWriter());
    }

    public static void error(HttpServletResponse response, int estado, String mensaje) throws IOException {
        enviar(response, estado, Map.of("mensaje", mensaje));
    }
}
