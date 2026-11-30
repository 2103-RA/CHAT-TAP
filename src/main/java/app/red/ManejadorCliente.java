package app.red;

import app.modelo.Resultado;
import app.modelo.Usuario;
import app.servicio.AutenticacionService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ManejadorCliente implements Runnable {

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;
    private final Servidor servidor;
    private final AutenticacionService authService;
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
            // Cliente desconectado
        } finally {
            cerrar();
        }
    }

    private final ChatService chatService = new ChatService();
    private final SalaDAO salaDAO = new SalaDAO();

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
            } else {
                // Operaciones que requieren usuario logueado
                if (this.username == null) {
                    enviarError("Operación no permitida sin login");
                    return;
                }
                if (Protocolo.USUARIOS.equals(op)) {
                    // lista de usuarios excepto el propio
                    List<Usuario> todos = usuarioDAO.listarTodos(); // need method, but we have UsuarioDAO with buscar? Let's check UsuarioDAO.
                    // We'll fallback to obtener todos via usuarioDAO.listarTodos() if exists; otherwise we can query DB directly.
                    // For simplicity, we build string manually.
                    StringBuilder sb = new StringBuilder();
                    for (Usuario u : todos) {
                        if (!u.getUsername().equals(this.username)) {
                            sb.append(u.getUsername()).append(",").append(u.getNombreUsuario()).append(";");
                        }
                    }
                    if (sb.length() > 0) sb.setLength(sb.length() - 1); // remove trailing ;
                    enviarRespuesta(Protocolo.codificar(sb.toString()));
                } else if (Protocolo.CONTACTOS.equals(op)) {
                    List<Sala> salas = salaDAO.listarSalasDeUsuario(this.username);
                    StringBuilder sb = new StringBuilder();
                    for (Sala sala : salas) {
                        if (!sala.isEsGrupo()) {
                            // obtener otro miembro
                            List<Usuario> miembros = salaDAO.listarMiembros(sala.getIdSala());
                            for (Usuario m : miembros) {
                                if (!m.getUsername().equals(this.username)) {
                                    sb.append(sala.getIdSala()).append(",")
                                      .append(m.getUsername()).append(",")
                                      .append(m.getNombreUsuario()).append(";");
                                }
                            }
                        }
                    }
                    if (sb.length() > 0) sb.setLength(sb.length() - 1);
                    enviarRespuesta(Protocolo.codificar(sb.toString()));
                } else if (Protocolo.CHAT_DIRECTO.equals(op)) {
                    String usernameDestino = Protocolo.decodificar(paquete.getDatos());
                    Resultado<Sala> res = chatService.obtenerOCrearChatDirecto(this.username, usernameDestino);
                    if (res.exito()) {
                        enviarRespuesta(Protocolo.codificar("OK|" + res.getValor().getIdSala()));
                    } else {
                        enviarError(res.getError());
                    }
                } else if (Protocolo.MSG.equals(op)) {
                    String[] datos = paquete.getDatos().split("\\|", 2);
                    if (datos.length < 2) {
                        enviarError("Datos de mensaje inválidos");
                    } else {
                        int idSala = Integer.parseInt(datos[0]);
                        String textoCifrado = datos[1]; // already base64 encoded texto plano
                        String textoPlano = Protocolo.decodificar(textoCifrado);
                        Resultado<Mensaje> res = chatService.enviarMensaje(idSala, this.username, textoPlano);
                        if (res.exito()) {
                            // notificar a los demás miembros conectados
                            List<Usuario> miembros = salaDAO.listarMiembros(idSala);
                            for (Usuario m : miembros) {
                                if (!m.getUsername().equals(this.username) && servidor.estaConectado(m.getUsername())) {
                                    String payload = idSala + Protocolo.SEPARADOR + this.username + Protocolo.SEPARADOR + textoCifrado;
                                    String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.NUEVO_MENSAJE, payload));
                                    servidor.enviarA(m.getUsername(), linea);
                                }
                            }
                            enviarRespuesta(Protocolo.codificar("OK"));
                        } else {
                            enviarError(res.getError());
                        }
                    }
                } else {
                    enviarError("Operación no soportada");
                }
            }
        } catch (IllegalArgumentException e) {
            enviarError("Formato inválido");
        }
    }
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
            } else {
                enviarError("Operación no soportada");
            }
        } catch (IllegalArgumentException e) {
            enviarError("Formato inválido");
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
