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
