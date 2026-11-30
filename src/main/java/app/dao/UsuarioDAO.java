package app.dao;

import app.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO implements Repositorio<Usuario, String> {

    @Override
    public Usuario guardar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (username, nombre_usuario, password_sha1) VALUES (?, ?, ?)";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getNombreUsuario());
            ps.setString(3, usuario.getPasswordSha1());
            ps.executeUpdate();
        }
        return buscarPorId(usuario.getUsername()).orElse(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(String username) throws SQLException {
        String sql = "SELECT username, nombre_usuario, password_sha1, fecha_registro FROM usuario WHERE username = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearUsuario(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT username, nombre_usuario, password_sha1, fecha_registro FROM usuario ORDER BY username";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        return usuarios;
    }

    @Override
    public boolean eliminar(String username) throws SQLException {
        String sql = "DELETE FROM usuario WHERE username = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE username = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Optional<Usuario> autenticar(String username, String passwordSha1) throws SQLException {
        String sql = "SELECT username, nombre_usuario, password_sha1, fecha_registro " +
                "FROM usuario WHERE username = ? AND password_sha1 = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordSha1);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearUsuario(rs));
                }
            }
        }
        return Optional.empty();
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("fecha_registro");
        LocalDateTime fecha = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new Usuario(
                rs.getString("username"),
                rs.getString("nombre_usuario"),
                rs.getString("password_sha1"),
                fecha
        );
    }
}