package com.inmobiliaria.dao;

import com.inmobiliaria.config.Conexion;
import com.inmobiliaria.model.Usuario;
import com.inmobiliaria.security.PasswordHash;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public List<Usuario> listar() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = """
                SELECT id, nombre, apellido, correo, rol, estado
                FROM usuarios
                ORDER BY id DESC
                """;
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        }
        return usuarios;
    }

    public Usuario autenticar(String correo, String password) throws SQLException {
        try (Connection cn = Conexion.conectar()) {
            Credencial credencial = buscarActiva(cn, correo);
            if (credencial == null) {
                return null;
            }
            String guardada = credencial.password();
            if (PasswordHash.tieneFormatoHash(guardada)) {
                return PasswordHash.verificar(password, guardada) ? credencial.usuario() : null;
            }
            if (!MessageDigest.isEqual(guardada.getBytes(StandardCharsets.UTF_8), password.getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            migrarPassword(cn, credencial.usuario().getId(), guardada, PasswordHash.generar(password));

            // Otra sesión puede migrar la misma cuenta o cambiarla antes de la actualización.
            Credencial actual = buscarActiva(cn, correo);
            return actual != null && PasswordHash.verificar(password, actual.password()) ? actual.usuario() : null;
        }
    }

    private Credencial buscarActiva(Connection cn, String correo) throws SQLException {
        String sql = """
                SELECT id, nombre, apellido, correo, password, rol, estado
                FROM usuarios
                WHERE correo = ? AND estado = 1
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Credencial(mapear(rs), rs.getString("password")) : null;
            }
        }
    }

    private void migrarPassword(Connection cn, int id, String anterior, String hash) throws SQLException {
        String sql = """
                UPDATE usuarios SET password = ?
                WHERE id = ? AND estado = 1 AND CAST(password AS BINARY) = CAST(? AS BINARY)
                """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.setString(3, anterior);
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("correo"),
                rs.getString("rol"), rs.getBoolean("estado"));
        usuario.setApellido(rs.getString("apellido"));
        return usuario;
    }

    private record Credencial(Usuario usuario, String password) {
    }
}
