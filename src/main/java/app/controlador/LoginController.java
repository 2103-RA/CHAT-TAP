package app.controlador;

import app.Main;
import app.red.ObservadorMensajes;
import app.red.PaqueteRed;
import app.red.Protocolo;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController implements ObservadorMensajes {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnEntrar;

    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        Main.getCliente().agregarObservador(this);
    }

    @FXML
    private void onEntrar() {
        String usuario = txtUsuario.getText();
        String password = txtPassword.getText();

        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            lblError.setText("Completa usuario y contraseña.");
            return;
        }

        lblError.setText("");
        btnEntrar.setDisable(true);

        String datos = usuario.trim() + "|" + Protocolo.codificar(password);
        String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.LOGIN, datos));

        new Thread(() -> Main.getCliente().enviar(linea)).start();
    }

    @FXML
    private void onIrARegistro() {
        Main.getCliente().quitarObservador(this);
        Main.cambiarEscena("/vista/registro.fxml", "CHAT TAP - Registro");
    }

    @Override
    public void alRecibir(PaqueteRed<String> paquete) {
        Platform.runLater(() -> {
            if (Protocolo.RESPUESTA.equals(paquete.getOperacion())) {
                String texto = Protocolo.decodificar(paquete.getDatos());
                if (texto.startsWith("OK|")) {
                    String nombreUsuario = texto.substring(3);
                    Main.setUsuarioActual(nombreUsuario);
                    Main.cambiarEscena("/vista/chat.fxml", "CHAT TAP - " + nombreUsuario);
                }
            } else if (Protocolo.ERROR.equals(paquete.getOperacion())) {
                lblError.setText(Protocolo.decodificar(paquete.getDatos()));
                btnEntrar.setDisable(false);
            }
        });
    }

    @Override
    public void alDesconectar() {
        Platform.runLater(() -> {
            lblError.setText("Se perdió la conexión con el servidor");
            btnEntrar.setDisable(true);
        });
    }
}
