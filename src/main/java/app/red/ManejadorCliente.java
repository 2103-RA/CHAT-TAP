package app.red;

import app.dao.SalaDAO;
import app.dao.UsuarioDAO;
import app.modelo.Mensaje;
import app.modelo.Resultado;
import app.modelo.Sala;
import app.modelo.Usuario;
import app.servicio.AutenticacionService;
import app.servicio.ChatService;
import app.servicio.GestorArchivos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import java.time.format.DateTimeFormatter;

public class ManejadorCliente implements Runnable {

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;
    private final Servidor servidor;
    private final AutenticacionService authService;
    private final ChatService chatService = new ChatService();
    private final GestorArchivos gestorArchivos = new GestorArchivos();
    private final SalaDAO salaDAO = new SalaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private String username;

    public ManejadorCliente(Socket socket, Servidor servidor, AutenticacionService authService) throws IOException {
        this.socket = socket;
        this.servidor = servidor;
        this.authService = authService;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    @Override
    public void run() {
        try {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                procesar(linea);
            }
        } catch (IOException e) {
            System.err.println("Cliente desconectado: " + e.getMessage());
        } finally {
            cerrar();
        }
    }

    public void procesar(String linea) {
        try {
            PaqueteRed<String> paquete = Protocolo.desdeLinea(linea);
            String op = paquete.getOperacion();

            if (Protocolo.PRUEBA.equals(op)) {
                String texto = Protocolo.decodificar(paquete.getDatos());
                enviarRespuesta(texto.toUpperCase());
            } else if (Protocolo.LOGIN.equals(op)) {
                procesarLogin(paquete.getDatos());
            } else if (Protocolo.REGISTRO.equals(op)) {
                procesarRegistro(paquete.getDatos());
            } else if (username == null) {
                enviarError("Operación no permitida sin login");
            } else {
                procesarOperacion(op, paquete.getDatos());
            }
        } catch (IllegalArgumentException e) {
            enviarError("Formato inválido");
        }
    }

    private void procesarOperacion(String op, String datos) {
        try {
            if (Protocolo.USUARIOS.equals(op)) {
                enviarRespuesta(listarUsuarios());
            } else if (Protocolo.CONTACTOS.equals(op)) {
                enviarRespuesta(listarContactos());
            } else if (Protocolo.CHAT_DIRECTO.equals(op)) {
                chatDirecto(Protocolo.decodificar(datos));
            } else if (Protocolo.CREAR_GRUPO.equals(op)) {
                crearGrupo(datos);
            } else if (Protocolo.HISTORIAL.equals(op)) {
                obtenerHistorial(datos);
            } else if (Protocolo.MARCAR_LEIDO.equals(op)) {
                salaDAO.marcarComoLeida(Integer.parseInt(datos.trim()), username);
            } else if (Protocolo.MSG.equals(op)) {
                enviarMensaje(datos);
            } else if (Protocolo.SUBIR_ARCHIVO.equals(op)) {
                subirArchivo(datos);
            } else if (Protocolo.DESCARGAR.equals(op)) {
                descargarArchivo(datos);
            } else {
                enviarError("Operación no soportada");
            }
        } catch (SQLException e) {
            enviarError("Error de base de datos: " + e.getMessage());
        }
    }

    private String listarUsuarios() throws SQLException {
        StringBuilder sb = new StringBuilder();
        for (Usuario u : usuarioDAO.listarTodos()) {
            if (!u.getUsername().equals(username)) {
                if (sb.length() > 0) {
                    sb.append(";");
                }
                sb.append(u.getUsername()).append(",").append(u.getNombreUsuario());
            }
        }
        return sb.toString();
    }

    private String listarContactos() throws SQLException {
        StringBuilder sb = new StringBuilder();
        for (Sala sala : salaDAO.listarSalasDeUsuario(username)) {
            int noLeidos = salaDAO.contarNoLeidos(sala.getIdSala(), username);
            if (sala.isEsGrupo()) {
                if (sb.length() > 0) {
                    sb.append(";");
                }
                sb.append(sala.getIdSala()).append(",")
                        .append("GRUPO").append(",")
                        .append(sala.getNombre()).append(",")
                        .append(noLeidos);
                continue;
            }
            for (Usuario m : salaDAO.listarMiembros(sala.getIdSala())) {
                if (!m.getUsername().equals(username)) {
                    if (sb.length() > 0) {
                        sb.append(";");
                    }
                    sb.append(sala.getIdSala()).append(",")
                            .append(m.getUsername()).append(",")
                            .append(m.getNombreUsuario()).append(",")
                            .append(noLeidos);
                }
            }
        }
        return sb.toString();
    }

    private void chatDirecto(String usernameDestino) {
        Resultado<Sala> res = chatService.obtenerOCrearChatDirecto(username, usernameDestino);
        if (res.exito()) {
            enviarRespuesta("OK|" + res.getValor().getIdSala());
        } else {
            enviarError(res.getError());
        }
    }

    private void crearGrupo(String datos) throws SQLException {
        String[] partes = datos.split("\\|", 2);
        if (partes.length < 2) {
            enviarError("Datos de grupo inválidos");
            return;
        }

        String nombreGrupo = Protocolo.decodificar(partes[0]).trim();
        List<String> miembros = new ArrayList<>();
        for (String u : partes[1].split(",")) {
            if (!u.isBlank()) {
                miembros.add(u.trim());
            }
        }

        Resultado<Sala> res = chatService.crearGrupo(username, nombreGrupo, miembros);
        if (!res.exito()) {
            enviarError(res.getError());
            return;
        }

        Sala sala = res.getValor();
        String payload = sala.getIdSala() + Protocolo.SEPARADOR + Protocolo.codificar(nombreGrupo);
        String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.NUEVO_GRUPO, payload));

        for (Usuario m : salaDAO.listarMiembros(sala.getIdSala())) {
            if (!m.getUsername().equals(username) && servidor.estaConectado(m.getUsername())) {
                servidor.enviarA(m.getUsername(), linea);
            }
        }

        enviarRespuesta("OK|" + sala.getIdSala() + "|" + nombreGrupo);
    }

    private void obtenerHistorial(String datos) throws SQLException {
        int idSala;
        try {
            idSala = Integer.parseInt(datos.trim());
        } catch (NumberFormatException e) {
            enviarError("ID de sala inválido");
            return;
        }

        Resultado<List<Mensaje>> res = chatService.historial(idSala, username);
        if (!res.exito()) {
            enviarError(res.getError());
            return;
        }

        salaDAO.marcarComoLeida(idSala, username);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        StringBuilder sb = new StringBuilder();
        for (Mensaje m : res.getValor()) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            String autor = m.getRemitenteUsername().equals(username) ? "Tú" : m.getRemitenteUsername();
            String fecha = m.getFechaEnvio() != null ? m.getFechaEnvio().format(fmt) : "";
            sb.append(m.getIdMensaje()).append(",")
                    .append(m.getTipo().name()).append(",")
                    .append(autor).append(",")
                    .append(fecha).append(",")
                    .append(Protocolo.codificar(m.getContenido()));
        }
        enviarRespuesta(sb.toString());
    }

    private void enviarMensaje(String datos) throws SQLException {
        String[] partes = datos.split("\\|", 2);
        if (partes.length < 2) {
            enviarError("Datos de mensaje inválidos");
            return;
        }

        int idSala = Integer.parseInt(partes[0]);
        String textoCodificado = partes[1];
        String textoPlano = Protocolo.decodificar(textoCodificado);

        Resultado<Mensaje> res = chatService.enviarMensaje(idSala, username, textoPlano);
        if (!res.exito()) {
            enviarError(res.getError());
            return;
        }

        salaDAO.marcarComoLeida(idSala, username);

        String payload = idSala + Protocolo.SEPARADOR + username + Protocolo.SEPARADOR + textoCodificado;
        String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.NUEVO_MENSAJE, payload));
        notificarMiembros(idSala, linea);

        enviarRespuesta("OK");
    }

    private void subirArchivo(String datos) {
        try {
            String[] partes = datos.split("\\|", 3);
            if (partes.length < 3) {
                enviarError("Datos de archivo inválidos");
                return;
            }

            int idSala = Integer.parseInt(partes[0]);
            String nombreCodificado = partes[1];
            String base64Bytes = partes[2];

            String nombreOriginal = Protocolo.decodificar(nombreCodificado);
            nombreOriginal = GestorArchivos.limpiarNombre(nombreOriginal);

            byte[] bytesArchivo = Base64.getDecoder().decode(base64Bytes);

            if (!GestorArchivos.tamanoPermitido(bytesArchivo.length)) {
                enviarError("El archivo excede el límite de 2 MB");
                return;
            }

            String nombreGuardado = gestorArchivos.guardar(nombreOriginal, bytesArchivo);

            Resultado<Mensaje> res = chatService.registrarArchivo(idSala, username, nombreOriginal, nombreGuardado);
            if (!res.exito()) {
                enviarError(res.getError());
                return;
            }

            salaDAO.marcarComoLeida(idSala, username);

            int idMensaje = res.getValor().getIdMensaje();
            String payload = idSala + Protocolo.SEPARADOR + username + Protocolo.SEPARADOR
                    + idMensaje + Protocolo.SEPARADOR + nombreCodificado;
            String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.NUEVO_ARCHIVO, payload));
            notificarMiembros(idSala, linea);

            enviarRespuesta("OK|" + idMensaje);
        } catch (Exception e) {
            enviarError("Error al subir archivo: " + e.getMessage());
        }
    }

    private void descargarArchivo(String datos) {
        try {
            int idMensaje = Integer.parseInt(datos.trim());

            Resultado<Mensaje> res = chatService.obtenerArchivo(idMensaje, username);
            if (!res.exito()) {
                enviarError(res.getError());
                return;
            }

            Mensaje mensaje = res.getValor();
            String contenido = mensaje.getContenido();
            String[] partesCont = contenido.split("\\|", 2);
            if (partesCont.length < 2) {
                enviarError("Formato de archivo inválido");
                return;
            }

            String nombreOriginal = partesCont[0];
            String nombreGuardado = partesCont[1];

            byte[] bytesArchivo = gestorArchivos.leer(nombreGuardado);
            String base64 = Base64.getEncoder().encodeToString(bytesArchivo);

            enviarRespuesta(nombreOriginal + "|" + base64);
        } catch (NumberFormatException e) {
            enviarError("ID de mensaje inválido");
        } catch (Exception e) {
            enviarError("Error al descargar archivo: " + e.getMessage());
        }
    }

    private void notificarMiembros(int idSala, String linea) throws SQLException {
        for (Usuario m : salaDAO.listarMiembros(idSala)) {
            if (!m.getUsername().equals(username) && servidor.estaConectado(m.getUsername())) {
                servidor.enviarA(m.getUsername(), linea);
            }
        }
    }

    private void procesarLogin(String datos) {
        String[] partes = datos.split("\\|", 2);
        if (partes.length < 2) {
            enviarError("Datos de login incompletos");
            return;
        }
        String usuario = partes[0];
        String password = Protocolo.decodificar(partes[1]);

        Resultado<Usuario> res = authService.iniciarSesion(usuario, password);
        if (res.exito()) {
            this.username = res.getValor().getUsername();
            servidor.registrarConectado(this.username, this);
            enviarRespuesta("OK|" + res.getValor().getNombreUsuario());
        } else {
            enviarError(res.getError());
        }
    }

    private void procesarRegistro(String datos) {
        String[] partes = datos.split("\\|", 3);
        if (partes.length < 3) {
            enviarError("Datos de registro incompletos");
            return;
        }
        String usuario = partes[0];
        String nombre = partes[1];
        String password = Protocolo.decodificar(partes[2]);

        Resultado<Usuario> res = authService.registrar(usuario, nombre, password);
        if (res.exito()) {
            enviarRespuesta("OK|Cuenta creada");
        } else {
            enviarError(res.getError());
        }
    }

    private void enviarRespuesta(String texto) {
        enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.RESPUESTA, Protocolo.codificar(texto))));
    }

    private void enviarError(String mensaje) {
        enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.ERROR, Protocolo.codificar(mensaje))));
    }

    public void enviar(String linea) {
        salida.println(linea);
        salida.flush();
    }

    public void cerrar() {
        if (username != null) {
            servidor.quitarConectado(username);
            username = null;
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar socket del cliente: " + e.getMessage());
        }
    }
}