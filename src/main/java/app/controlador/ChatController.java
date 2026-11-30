package app.controlador;

import app.Main;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ChatController {

    @FXML
    private Label lblUsuario;

    @FXML
    public void initialize() {
        String usuario = Main.getUsuarioActual();
        if (usuario != null && !usuario.isBlank()) {
            lblUsuario.setText("Sesión iniciada como: " + usuario);
        }
    }

    @FXML
    private void onCerrarSesion() {
        Main.setUsuarioActual(null);
        Main.cambiarEscena("/vista/login.fxml", "CHAT TAP - Iniciar sesión");
    }
}
