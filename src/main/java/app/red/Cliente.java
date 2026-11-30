package app.red;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Cliente {

    private Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private final List<ObservadorMensajes> observadores = new CopyOnWriteArrayList<>();

    public void conectar(String host, int puerto) throws IOException {
        socket = new Socket(host, puerto);
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    public void enviar(String linea) {
        if (salida != null) {
            salida.println(linea);
            salida.flush();
        }
    }

    public void iniciarEscucha() {
        Thread hilo = new Thread(() -> {
            try {
                String linea;
                while ((linea = entrada.readLine()) != null) {
                    PaqueteRed<String> paquete = Protocolo.desdeLinea(linea);
                    for (ObservadorMensajes obs : observadores) {
                        obs.alRecibir(paquete);
                    }
                }
            } catch (IOException e) {
                // Conexión cerrada o caída
            } finally {
                for (ObservadorMensajes obs : observadores) {
                    obs.alDesconectar();
                }
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    public void agregarObservador(ObservadorMensajes observador) {
        if (observador != null) {
            observadores.add(observador);
        }
    }

    public void quitarObservador(ObservadorMensajes observador) {//para que no se cicle el login
        observadores.remove(observador);
    }

    public void desconectar() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al desconectar cliente: " + e.getMessage());
        }
    }
}
