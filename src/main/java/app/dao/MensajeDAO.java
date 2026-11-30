package app.dao;

import app.modelo.Mensaje;
import app.modelo.TipoMensaje;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MensajeDAO implements Repositorio<Mensaje, Integer> {

    @Override
    public Mensaje guardar(Mensaje mensaje) throws SQLException {
        String sql = "INSERT INTO mensaje (sala_id, remitente_username, contenido, tipo) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mensaje.getIdSala());
            ps.setString(2, mensaje.getRemitenteUsername());
            ps.setString(3, mensaje.getContenido());
            ps.setString(4, mensaje.getTipo().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    return buscarPorId(idGenerado).orElse(mensaje);
                }
            }
        }
        return mensaje;
    }

    @Override
    public Optional<Mensaje> buscarPorId(Integer idMensaje) throws SQLException {
        String sql = "SELECT id_mensaje, sala_id, remitente_username, contenido, tipo, fecha_envio " +
                "FROM mensaje WHERE id_mensaje = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMensaje);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearMensaje(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Mensaje> listarTodos() throws SQLException {
        String sql = "SELECT id_mensaje, sala_id, remitente_username, contenido, tipo, fecha_envio " +
                "FROM mensaje ORDER BY fecha_envio ASC";
        List<Mensaje> mensajes = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mensajes.add(mapearMensaje(rs));
            }
        }
        return mensajes;
    }

    @Override
    public boolean eliminar(Integer idMensaje) throws SQLException {
        String sql = "DELETE FROM mensaje WHERE id_mensaje = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMensaje);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Mensaje> listarPorSala(int idSala) throws SQLException {
        String sql = "SELECT id_mensaje, sala_id, remitente_username, contenido, tipo, fecha_envio " +
                "FROM mensaje WHERE sala_id = ? ORDER BY fecha_envio ASC, id_mensaje ASC";
        List<Mensaje> mensajes = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mensajes.add(mapearMensaje(rs));
                }
            }
        }
        return mensajes;
    }

    private Mensaje mapearMensaje(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("fecha_envio");
        LocalDateTime fecha = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new Mensaje(
                rs.getInt("id_mensaje"),
                rs.getInt("sala_id"),
                rs.getString("remitente_username"),
                rs.getString("contenido"),
                TipoMensaje.valueOf(rs.getString("tipo")),
                fecha
        );
    }
}