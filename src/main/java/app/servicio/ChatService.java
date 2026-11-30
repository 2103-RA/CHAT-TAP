package app.servicio;

import app.dao.MensajeDAO;
import app.dao.SalaDAO;
import app.dao.UsuarioDAO;
import app.modelo.Mensaje;
import app.modelo.Resultado;
import app.modelo.Sala;
import app.modelo.TipoMensaje;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ChatService {

    private final SalaDAO salaDAO;
    private final MensajeDAO mensajeDAO;
    private final UsuarioDAO usuarioDAO;

    public ChatService() {
        this(new SalaDAO(), new MensajeDAO(), new UsuarioDAO());
    }

    public ChatService(SalaDAO salaDAO, MensajeDAO mensajeDAO, UsuarioDAO usuarioDAO) {
        this.salaDAO = salaDAO;
        this.mensajeDAO = mensajeDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public Resultado<Sala> obtenerOCrearChatDirecto(String userA, String userB) {
        if (userA == null || userA.isBlank() || userB == null || userB.isBlank()) {
            return Resultado.fallo("Ambos usuarios son obligatorios.");
        }
        String a = userA.trim();
        String b = userB.trim();

        if (a.equalsIgnoreCase(b)) {
            return Resultado.fallo("No puedes crear un chat directo contigo mismo.");
        }

        try {
            if (!usuarioDAO.existeUsername(a) || !usuarioDAO.existeUsername(b)) {
                return Resultado.fallo("Uno o ambos usuarios no existen.");
            }

            Optional<Sala> existente = salaDAO.buscarChatDirecto(a, b);
            if (existente.isPresent()) {
                return Resultado.ok(existente.get());
            }

            Sala nueva = salaDAO.guardar(new Sala(0, null, false, a, LocalDateTime.now()));
            salaDAO.agregarMiembro(nueva.getIdSala(), a);
            salaDAO.agregarMiembro(nueva.getIdSala(), b);
            return Resultado.ok(nueva);
        } catch (SQLException e) {
            return Resultado.fallo("Error al obtener o crear chat directo: " + e.getMessage());
        }
    }

    public Resultado<Sala> crearGrupo(String creador, String nombre, List<String> miembros) {
        if (creador == null || creador.isBlank()) {
            return Resultado.fallo("El creador del grupo es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            return Resultado.fallo("El nombre del grupo no puede estar vacío.");
        }

        String creadorLimpio = creador.trim();
        Set<String> participantes = new LinkedHashSet<>();
        participantes.add(creadorLimpio);
        if (miembros != null) {
            for (String m : miembros) {
                if (m != null && !m.isBlank()) {
                    participantes.add(m.trim());
                }
            }
        }

        if (participantes.size() < 2) {
            return Resultado.fallo("Un grupo debe tener al menos 2 participantes.");
        }

        try {
            for (String user : participantes) {
                if (!usuarioDAO.existeUsername(user)) {
                    return Resultado.fallo("El usuario '" + user + "' no existe.");
                }
            }

            Sala grupo = salaDAO.guardar(new Sala(0, nombre.trim(), true, creadorLimpio, LocalDateTime.now()));
            for (String user : participantes) {
                salaDAO.agregarMiembro(grupo.getIdSala(), user);
            }
            return Resultado.ok(grupo);
        } catch (SQLException e) {
            return Resultado.fallo("Error al crear el grupo: " + e.getMessage());
        }
    }

    public Resultado<Mensaje> enviarMensaje(int idSala, String remitente, String texto) {
        if (idSala <= 0) {
            return Resultado.fallo("Sala inválida.");
        }
        if (remitente == null || remitente.isBlank()) {
            return Resultado.fallo("El remitente es obligatorio.");
        }
        if (texto == null || texto.isBlank()) {
            return Resultado.fallo("No puedes enviar un mensaje vacío.");
        }

        try {
            if (salaDAO.buscarPorId(idSala).isEmpty()) {
                return Resultado.fallo("La sala no existe.");
            }
            if (!salaDAO.esMiembro(idSala, remitente.trim())) {
                return Resultado.fallo("No perteneces a esta sala.");
            }

            String textoCifrado = Cifrado.cifrarAes(texto);
            Mensaje guardado = mensajeDAO.guardar(
                    new Mensaje(0, idSala, remitente.trim(), textoCifrado, TipoMensaje.TEXTO, LocalDateTime.now())
            );

            // Devolvemos el mensaje con el texto plano para mostrarlo directo en la interfaz
            Mensaje paraVista = new Mensaje(
                    guardado.getIdMensaje(),
                    guardado.getIdSala(),
                    guardado.getRemitenteUsername(),
                    texto,
                    guardado.getTipo(),
                    guardado.getFechaEnvio()
            );
            return Resultado.ok(paraVista);
        } catch (SQLException e) {
            return Resultado.fallo("Error al enviar el mensaje: " + e.getMessage());
        }
    }

    public Resultado<List<Mensaje>> historial(int idSala, String solicitante) {
        if (idSala <= 0) {
            return Resultado.fallo("Sala inválida.");
        }
        if (solicitante == null || solicitante.isBlank()) {
            return Resultado.fallo("El solicitante es obligatorio.");
        }

        try {
            if (!salaDAO.esMiembro(idSala, solicitante.trim())) {
                return Resultado.fallo("No perteneces a esta sala.");
            }
            List<Mensaje> cifrados = mensajeDAO.listarPorSala(idSala);
            List<Mensaje> descifrados = new ArrayList<>(cifrados.size());

            for (Mensaje m : cifrados) {
                String contenido = m.getContenido();
                if (m.getTipo() == TipoMensaje.TEXTO) {
                    contenido = Cifrado.descifrarAes(contenido);
                }
                descifrados.add(new Mensaje(
                        m.getIdMensaje(),
                        m.getIdSala(),
                        m.getRemitenteUsername(),
                        contenido,
                        m.getTipo(),
                        m.getFechaEnvio()
                ));
            }
            return Resultado.ok(descifrados);
        } catch (SQLException e) {
            return Resultado.fallo("Error al consultar historial: " + e.getMessage());
        }
    }

    /**
     * Registra un mensaje de tipo ARCHIVO en la base de datos.
     * El contenido se guarda como {@code nombreOriginal|nombreGuardado}.
     * Los archivos NO se cifran.
     *
     * @param idSala         sala donde se envía el archivo
     * @param remitente      username del remitente
     * @param nombreOriginal nombre original del archivo
     * @param nombreGuardado nombre UUID asignado en disco
     * @return resultado con el mensaje guardado
     */
    public Resultado<Mensaje> registrarArchivo(int idSala, String remitente,
                                               String nombreOriginal, String nombreGuardado) {
        if (idSala <= 0) {
            return Resultado.fallo("Sala inválida.");
        }
        if (remitente == null || remitente.isBlank()) {
            return Resultado.fallo("El remitente es obligatorio.");
        }

        try {
            if (salaDAO.buscarPorId(idSala).isEmpty()) {
                return Resultado.fallo("La sala no existe.");
            }
            if (!salaDAO.esMiembro(idSala, remitente.trim())) {
                return Resultado.fallo("No perteneces a esta sala.");
            }

            String contenido = nombreOriginal + "|" + nombreGuardado;
            Mensaje guardado = mensajeDAO.guardar(
                    new Mensaje(0, idSala, remitente.trim(), contenido, TipoMensaje.ARCHIVO, LocalDateTime.now())
            );
            return Resultado.ok(guardado);
        } catch (SQLException e) {
            return Resultado.fallo("Error al registrar archivo: " + e.getMessage());
        }
    }

    /**
     * Busca un mensaje de tipo ARCHIVO y verifica que el solicitante
     * pertenezca a la sala correspondiente.
     *
     * @param idMensaje   identificador del mensaje
     * @param solicitante username del usuario que quiere descargar
     * @return resultado con el mensaje encontrado
     */
    public Resultado<Mensaje> obtenerArchivo(int idMensaje, String solicitante) {
        if (solicitante == null || solicitante.isBlank()) {
            return Resultado.fallo("El solicitante es obligatorio.");
        }

        try {
            Optional<Mensaje> opt = mensajeDAO.buscarPorId(idMensaje);
            if (opt.isEmpty()) {
                return Resultado.fallo("Mensaje no encontrado.");
            }

            Mensaje mensaje = opt.get();
            if (mensaje.getTipo() != TipoMensaje.ARCHIVO) {
                return Resultado.fallo("El mensaje no es un archivo.");
            }
            if (!salaDAO.esMiembro(mensaje.getIdSala(), solicitante.trim())) {
                return Resultado.fallo("No perteneces a esta sala.");
            }

            return Resultado.ok(mensaje);
        } catch (SQLException e) {
            return Resultado.fallo("Error al obtener archivo: " + e.getMessage());
        }
    }
}