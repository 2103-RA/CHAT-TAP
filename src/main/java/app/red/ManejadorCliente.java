package app.red;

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

    public ManejadorCliente(Socket socket, Servidor servidor) throws IOException {
        this.socket = socket;
        this.servidor = servidor;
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
            if (Protocolo.PRUEBA.equals(paquete.getOperacion())) {
                String texto = Protocolo.decodificar(paquete.getDatos());
                String respuesta = Protocolo.codificar(texto.toUpperCase());
                enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.RESPUESTA, respuesta)));
            } else {
                String error = Protocolo.codificar("Operación no soportada");
                enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.ERROR, error)));
            }
        } catch (IllegalArgumentException e) {
            String error = Protocolo.codificar("Formato inválido");
            enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.ERROR, error)));
        }
    }

    public void enviar(String linea) {
        salida.println(linea);
        salida.flush();
    }

    public void cerrar() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar socket del cliente: " + e.getMessage());
        }
    }
}
