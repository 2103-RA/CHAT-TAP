package app.servicio;

import app.dao.UsuarioDAO;
import app.modelo.Resultado;
import app.modelo.Usuario;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

public class AutenticacionService {

    private static final Pattern PATRON_USERNAME = Pattern.compile("^[a-zA-Z0-9_]{3,30}$");
    private final UsuarioDAO usuarioDAO;

    public AutenticacionService() {
        this(new UsuarioDAO());
    }

    public AutenticacionService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Resultado<Usuario> registrar(String username, String nombre, String password) {
        if (username == null || username.isBlank() ||
                nombre == null || nombre.isBlank() ||
                password == null || password.isBlank()) {
            return Resultado.fallo("Todos los campos son obligatorios.");
        }

        String userLimpio = username.trim();
        String nombreLimpio = nombre.trim();

        if (!PATRON_USERNAME.matcher(userLimpio).matches()) {
            return Resultado.fallo("El username debe tener entre 3 y 30 caracteres (solo letras, números o guion bajo).");
        }

        if (password.length() < 4) {
            return Resultado.fallo("La contraseña debe tener al menos 4 caracteres.");
        }

        try {
            if (usuarioDAO.existeUsername(userLimpio)) {
                return Resultado.fallo("El username '" + userLimpio + "' ya está registrado.");
            }

            String hash = Cifrado.hashSha1(password);
            Usuario nuevo = new Usuario(userLimpio, nombreLimpio, hash, LocalDateTime.now());
            Usuario guardado = usuarioDAO.guardar(nuevo);
            return Resultado.ok(guardado);
        } catch (SQLException e) {
            return Resultado.fallo("Error de base de datos al registrar: " + e.getMessage());
        }
    }

    public Resultado<Usuario> iniciarSesion(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Resultado.fallo("Ingresa tu username y contraseña.");
        }

        try {
            String hash = Cifrado.hashSha1(password);
            Optional<Usuario> usuario = usuarioDAO.autenticar(username.trim(), hash);
            if (usuario.isEmpty()) {
                return Resultado.fallo("Usuario o contraseña incorrectos.");
            }
            return Resultado.ok(usuario.get());
        } catch (SQLException e) {
            return Resultado.fallo("Error de base de datos al iniciar sesión: " + e.getMessage());
        }
    }
}