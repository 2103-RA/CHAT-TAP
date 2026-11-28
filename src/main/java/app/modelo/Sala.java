package app.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Representa una conversación del sistema, ya sea un chat directo (uno a uno)
 * o una sala grupal con nombre personalizado.
 * Corresponde a la tabla {@code sala} y su relación con {@code miembros_sala}.
 */
public class Sala {

    private Integer idSala;
    private String nombre; // Nulo en chats individuales
    private boolean esGrupo;
    private String creadaPor;
    private LocalDateTime fechaCreacion;
    private List<Usuario> miembros;

    public Sala() {
        this.miembros = new ArrayList<>();
    }

    public Sala(Integer idSala, String nombre, boolean esGrupo, String creadaPor, LocalDateTime fechaCreacion) {
        this.idSala = idSala;
        this.nombre = nombre;
        this.esGrupo = esGrupo;
        this.creadaPor = creadaPor;
        this.fechaCreacion = fechaCreacion;
        this.miembros = new ArrayList<>();
    }

    /**
     * Indica si la sala corresponde a un chat individual (uno a uno).
     *
     * @return {@code true} cuando {@code esGrupo} es {@code false}; {@code false} en caso contrario.
     */
    public boolean esChatDirecto() {
        return !this.esGrupo;
    }

    /**
     * Agrega un usuario a la lista de miembros evitando duplicados y valores nulos.
     *
     * @param usuario usuario participante de la sala
     */
    public void agregarMiembro(Usuario usuario) {
        if (usuario != null && !this.miembros.contains(usuario)) {
            this.miembros.add(usuario);
        }
    }

    public Integer getIdSala() {
        return idSala;
    }

    public void setIdSala(Integer idSala) {
        this.idSala = idSala;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isEsGrupo() {
        return esGrupo;
    }

    public void setEsGrupo(boolean esGrupo) {
        this.esGrupo = esGrupo;
    }

    public String getCreadaPor() {
        return creadaPor;
    }

    public void setCreadaPor(String creadaPor) {
        this.creadaPor = creadaPor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<Usuario> getMiembros() {
        return miembros;
    }

    public void setMiembros(List<Usuario> miembros) {
        this.miembros = (miembros != null) ? miembros : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sala sala)) return false;
        return Objects.equals(idSala, sala.idSala);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSala);
    }

    @Override
    public String toString() {
        return "Sala{" +
                "idSala=" + idSala +
                ", nombre='" + nombre + '\'' +
                ", esGrupo=" + esGrupo +
                ", creadaPor='" + creadaPor + '\'' +
                ", miembros=" + miembros.size() +
                '}';
    }
}