package app.dao;

import app.modelo.Sala;
import app.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SalaDAO implements Repositorio<Sala, Integer> {

    @Override
    public Sala guardar(Sala sala) throws SQLException {
        String sql = "INSERT INTO sala (nombre_sala, es_grupo, creada_por) VALUES (?, ?, ?)";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (sala.isEsGrupo()) {
                ps.setString(1, sala.getNombre());
            } else {
                ps.setNull(1, Types.VARCHAR);
            }
            ps.setBoolean(2, sala.isEsGrupo());
            if (sala.getCreadaPor() != null) {
                ps.setString(3, sala.getCreadaPor());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    return buscarPorId(idGenerado).orElse(sala);
                }
            }
        }
        return sala;
    }

    @Override
    public Optional<Sala> buscarPorId(Integer idSala) throws SQLException {
        String sql = "SELECT id_sala, nombre_sala, es_grupo, creada_por, fecha_creacion FROM sala WHERE id_sala = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSala(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Sala> listarTodos() throws SQLException {
        String sql = "SELECT id_sala, nombre_sala, es_grupo, creada_por, fecha_creacion FROM sala ORDER BY id_sala";
        List<Sala> salas = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                salas.add(mapearSala(rs));
            }
        }
        return salas;
    }

    @Override
    public boolean eliminar(Integer idSala) throws SQLException {
        String sql = "DELETE FROM sala WHERE id_sala = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            return ps.executeUpdate() > 0;
        }
    }

    public void agregarMiembro(int idSala, String username) throws SQLException {
        String sql = "INSERT IGNORE INTO miembros_sala (sala_id, usuario_username) VALUES (?, ?)";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            ps.setString(2, username);
            ps.executeUpdate();
        }
    }

    public List<Sala> listarSalasDeUsuario(String username) throws SQLException {
        String sql = "SELECT s.id_sala, s.nombre_sala, s.es_grupo, s.creada_por, s.fecha_creacion " +
                "FROM sala s " +
                "INNER JOIN miembros_sala m ON s.id_sala = m.sala_id " +
                "WHERE m.usuario_username = ? " +
                "ORDER BY s.fecha_creacion DESC";
        List<Sala> salas = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    salas.add(mapearSala(rs));
                }
            }
        }
        return salas;
    }

    public List<Usuario> listarMiembros(int idSala) throws SQLException {
        String sql = "SELECT u.username, u.nombre_usuario, u.password_sha1, u.fecha_registro " +
                "FROM usuario u " +
                "INNER JOIN miembros_sala m ON u.username = m.usuario_username " +
                "WHERE m.sala_id = ? " +
                "ORDER BY u.username";
        List<Usuario> miembros = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_registro");
                    LocalDateTime fecha = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    miembros.add(new Usuario(
                            rs.getString("username"),
                            rs.getString("nombre_usuario"),
                            rs.getString("password_sha1"),
                            fecha
                    ));
                }
            }
        }
        return miembros;
    }

    public Optional<Sala> buscarChatDirecto(String usuarioA, String usuarioB) throws SQLException {
        String sql = "SELECT s.id_sala, s.nombre_sala, s.es_grupo, s.creada_por, s.fecha_creacion " +
                "FROM sala s " +
                "INNER JOIN miembros_sala m1 ON s.id_sala = m1.sala_id AND m1.usuario_username = ? " +
                "INNER JOIN miembros_sala m2 ON s.id_sala = m2.sala_id AND m2.usuario_username = ? " +
                "WHERE s.es_grupo = FALSE " +
                "LIMIT 1";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuarioA);
            ps.setString(2, usuarioB);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSala(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean esMiembro(int idSala, String username) throws SQLException {
        String sql = "SELECT 1 FROM miembros_sala WHERE sala_id = ? AND usuario_username = ?";
        try (Connection conn = Conexion.getInstancia().nuevaConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int contarNoLeidos(int idSala, String username) throws SQLException {
        try (Connection conn = Conexion.getInstancia().nuevaConexion()) {
            asegurarTablaLectura(conn);
            String sql = "SELECT COUNT(*) FROM mensaje m " +
                    "WHERE m.sala_id = ? " +
                    "AND m.remitente_username <> ? " +
                    "AND m.id_mensaje > COALESCE((" +
                    "  SELECT l.ultimo_mensaje_id FROM lectura_sala l " +
                    "  WHERE l.sala_id = ? AND l.usuario_username = ?" +
                    "), 0)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idSala);
                ps.setString(2, username);
                ps.setInt(3, idSala);
                ps.setString(4, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return 0;
    }

    public void marcarComoLeida(int idSala, String username) throws SQLException {
        try (Connection conn = Conexion.getInstancia().nuevaConexion()) {
            asegurarTablaLectura(conn);
            int maxId = 0;
            String sqlMax = "SELECT COALESCE(MAX(id_mensaje), 0) FROM mensaje WHERE sala_id = ?";
            try (PreparedStatement psMax = conn.prepareStatement(sqlMax)) {
                psMax.setInt(1, idSala);
                try (ResultSet rs = psMax.executeQuery()) {
                    if (rs.next()) {
                        maxId = rs.getInt(1);
                    }
                }
            }

            String sqlUpsert = "INSERT INTO lectura_sala (sala_id, usuario_username, ultimo_mensaje_id) " +
                    "VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE ultimo_mensaje_id = GREATEST(ultimo_mensaje_id, VALUES(ultimo_mensaje_id))";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpsert)) {
                ps.setInt(1, idSala);
                ps.setString(2, username);
                ps.setInt(3, maxId);
                ps.executeUpdate();
            }
        }
    }

    private void asegurarTablaLectura(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS lectura_sala (" +
                "sala_id INT NOT NULL, " +
                "usuario_username VARCHAR(50) NOT NULL, " +
                "ultimo_mensaje_id INT NOT NULL DEFAULT 0, " +
                "PRIMARY KEY (sala_id, usuario_username)" +
                ")";
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    private Sala mapearSala(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("fecha_creacion");
        LocalDateTime fecha = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new Sala(
                rs.getInt("id_sala"),
                rs.getString("nombre_sala"),
                rs.getBoolean("es_grupo"),
                rs.getString("creada_por"),
                fecha
        );
    }
}