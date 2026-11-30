package app.red;

import app.servicio.AutenticacionService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {

    private ServerSocket servidorSocket;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final ConcurrentHashMap<String, ManejadorCliente> conectados = new ConcurrentHashMap<>();
    private final AutenticacionService authService = new AutenticacionService();

    public void iniciar(int puerto) throws IOException {
        servidorSocket = new ServerSocket(puerto);
        while (!servidorSocket.isClosed()) {
            try {
                Socket cliente = servidorSocket.accept();
                pool.execute(new ManejadorCliente(cliente, this, authService));
            } catch (IOException e) {
                // Si se cerró el servidor a propósito, salimos del bucle
                if (servidorSocket.isClosed()) {
                    break;
                }
            }
        }
    }

    public int getPuerto() {
        return servidorSocket != null ? servidorSocket.getLocalPort() : -1;
    }

    public void registrarConectado(String username, ManejadorCliente manejador) {
        if (username != null && manejador != null) {
            conectados.put(username, manejador);
        }
    }

    public void quitarConectado(String username) {
        if (username != null) {
            conectados.remove(username);
        }
    }

    /**
     * Verifica si el usuario está conectado al servidor.
     */
    public boolean estaConectado(String username) {
        return username != null && conectados.containsKey(username);
    }

    /**
     * Envía una línea a un cliente conectado si está activo.
     */
    public void enviarA(String username, String linea) {
        ManejadorCliente mc = conectados.get(username);
        if (mc != null) {
            mc.enviar(linea);
        }
    }

    public void detener() {
        try {
            if (servidorSocket != null && !servidorSocket.isClosed()) {
                servidorSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar servidor: " + e.getMessage());
        }
        pool.shutdownNow();
    }


    //Correr el servidor antes de iniciar el programa
    public static void main(String[] args) {
        Servidor servidor = new Servidor();
        try {
            System.out.println("Servidor iniciado en el puerto 5000...");
            servidor.iniciar(5000);
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
