package app.modelo;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa un mensaje enviado dentro de una sala (texto o referencia a archivo).
 * Corresponde a la tabla {@code mensaje} de la base de datos.
 */
public class Mensaje {

    private Integer idMensaje;
    private Integer idSala;
    private String remitenteUsername;
    private String contenido;
    private TipoMensaje tipo;
    private LocalDateTime fechaEnvio;

    public Mensaje() {
    }

    public Mensaje(Integer idMensaje, Integer idSala, String remitenteUsername,
                   String contenido, TipoMensaje tipo, LocalDateTime fechaEnvio) {
        this.idMensaje = idMensaje;
        this.idSala = idSala;
        this.remitenteUsername = remitenteUsername;
        this.contenido = contenido;
        this.tipo = tipo;
        this.fechaEnvio = fechaEnvio;
    }

    public Integer getIdMensaje() {
        return idMensaje;
    }

    public void setIdMensaje(Integer idMensaje) {
        this.idMensaje = idMensaje;
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public String getRemitenteUsername() {
        return remitenteUsername;
    }

    public void setRemitenteUsername(String remitenteUsername) {
        this.remitenteUsername = remitenteUsername;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public TipoMensaje getTipo() {
        return tipo;
    }

    public void setTipo(TipoMensaje tipo) {
        this.tipo = tipo;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mensaje mensaje)) return false;
        return Objects.equals(idMensaje, mensaje.idMensaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idMensaje);
    }

    @Override
    public String toString() {
        return "Mensaje{" +
                "idMensaje=" + idMensaje +
                ", idSala=" + idSala +
                ", remitenteUsername='" + remitenteUsername + '\'' +
                ", tipo=" + tipo +
                ", fechaEnvio=" + fechaEnvio +
                '}';
    }
}