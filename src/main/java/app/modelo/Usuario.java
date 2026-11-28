package app.modelo;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa a un usuario registrado en el sistema de chat.
 * Corresponde a la tabla {@code usuario} de la base de datos.
 */
public class Usuario {

    private String username;
    private String nombreUsuario;
    private String passwordSha1;
    private LocalDateTime fechaRegistro;

    public Usuario() {
    }

    public Usuario(String username, String nombreUsuario, String passwordSha1, LocalDateTime fechaRegistro) {
        this.username = username;
        this.nombreUsuario = nombreUsuario;
        this.passwordSha1 = passwordSha1;
        this.fechaRegistro = fechaRegistro;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getPasswordSha1() {
        return passwordSha1;
    }

    public void setPasswordSha1(String passwordSha1) {
        this.passwordSha1 = passwordSha1;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario usuario)) return false;
        return Objects.equals(username, usuario.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "username='" + username + '\'' +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                ", fechaRegistro=" + fechaRegistro +
                '}';
    }
}
