package app;

import app.red.Cliente;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Stage stagePrincipal;
    private static final Cliente cliente = new Cliente();
    private static String usuarioActual;

    @Override
    public void start(Stage primaryStage) {
        stagePrincipal = primaryStage;
        try {
            cliente.conectar("localhost", 5000);
            cliente.iniciarEscucha();
        } catch (IOException e) {
            System.err.println("No se pudo conectar al servidor: " + e.getMessage());
        }
        cambiarEscena("/vista/login.fxml", "CHAT TAP - Iniciar sesión");
        primaryStage.show();
    }

    @Override
    public void stop() {
        cliente.desconectar();
    }

    public static void cambiarEscena(String fxml, String titulo) {
        try {
            Parent raiz = FXMLLoader.load(Main.class.getResource(fxml));
            stagePrincipal.setTitle(titulo);
            stagePrincipal.setScene(new Scene(raiz, 800, 600));
        } catch (IOException e) {
            System.err.println("Error al cargar vista " + fxml + ": " + e.getMessage());
        }
    }

    public static Cliente getCliente() {
        return cliente;
    }

    public static String getUsuarioActual() {
        return usuarioActual;
    }

    public static void setUsuarioActual(String usuarioActual) {
        Main.usuarioActual = usuarioActual;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
