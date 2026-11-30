package app.controlador;

import app.Main;
import app.red.ObservadorMensajes;
import app.red.PaqueteRed;
import app.red.Protocolo;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegistroController implements ObservadorMensajes {

    @FXML
    private TextField txtUsuario;

    @FXML
    private TextField txtNombre;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmacion;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        Main.getCliente().agregarObservador(this);
    }

    @FXML
    private void onRegistrar() {
        String usuario = txtUsuario.getText();
        String nombre = txtNombre.getText();
        String password = txtPassword.getText();
        String confirmacion = txtConfirmacion.getText();

        if (usuario == null || usuario.isBlank() ||
                nombre == null || nombre.isBlank() ||
                password == null || password.isBlank() ||
                confirmacion == null || confirmacion.isBlank()) {
            lblError.setText("Todos los campos son obligatorios.");
            return;
        }

        if (!password.equals(confirmacion)) {
            lblError.setText("Las contraseñas no coinciden.");
            return;
        }

        lblError.setText("");
        btnRegistrar.setDisable(true);

        String datos = usuario.trim() + "|" + nombre.trim() + "|" + Protocolo.codificar(password);
        String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.REGISTRO, datos));

        new Thread(() -> Main.getCliente().enviar(linea)).start();
    }

    @FXML
    private void onIrALogin() {
        Main.getCliente().quitarObservador(this);
        Main.cambiarEscena("/vista/login.fxml", "CHAT TAP - Iniciar sesión");
    }

    @Override
    public void alRecibir(PaqueteRed<String> paquete) {
        Platform.runLater(() -> {
            if (Protocolo.RESPUESTA.equals(paquete.getOperacion())) {
                String texto = Protocolo.decodificar(paquete.getDatos());
                if (texto.startsWith("OK|")) {
                    Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                    alerta.setTitle("Registro exitoso");
                    alerta.setHeaderText(null);
                    alerta.setContentText("Cuenta creada correctamente. Ya puedes iniciar sesión.");
                    alerta.showAndWait();
                    Main.getCliente().quitarObservador(this);
                    Main.cambiarEscena("/vista/login.fxml", "CHAT TAP - Iniciar sesión");
                }
            } else if (Protocolo.ERROR.equals(paquete.getOperacion())) {
                lblError.setText(Protocolo.decodificar(paquete.getDatos()));
                btnRegistrar.setDisable(false);
            }
        });
    }

    @Override
    public void alDesconectar() {
        Platform.runLater(() -> {
            lblError.setText("Se perdió la conexión con el servidor");
            btnRegistrar.setDisable(true);
        });
    }
}
