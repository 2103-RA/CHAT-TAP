package app.controlador;

import app.Main;
import app.red.ObservadorMensajes;
import app.red.PaqueteRed;
import app.red.Protocolo;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ChatController implements ObservadorMensajes {

    @FXML
    private Label lblUsuario;

    @FXML
    private Button btnNuevoChat;

    @FXML
    private Button btnEnviar;

    @FXML
    private ListView<Contacto> lstContactos;

    @FXML
    private TextArea txtConversacion;

    @FXML
    private TextField txtMensaje;

    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private final Map<Integer, String> conversaciones = new HashMap<>();
    private Contacto contactoActual;
    private String esperando = "";
    private String pendienteUsername;
    private String pendienteNombre;

    @FXML
    public void initialize() {
        lblUsuario.setText("Sesión iniciada como: " + Main.getUsuarioActual());
        lstContactos.setItems(contactos);
        txtConversacion.setEditable(false);

        lstContactos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            contactoActual = nuevo;
            if (nuevo == null) {
                txtConversacion.clear();
            } else {
                txtConversacion.setText(conversaciones.getOrDefault(nuevo.idSala, ""));
            }
        });

        Main.getCliente().agregarObservador(this);

        esperando = Protocolo.CONTACTOS;
        enviar(Protocolo.CONTACTOS, "");
    }

    @FXML
    private void onNuevoChat() {
        esperando = Protocolo.USUARIOS;
        enviar(Protocolo.USUARIOS, "");
    }

    @FXML
    private void onEnviar() {
        String texto = txtMensaje.getText();
        if (contactoActual == null || texto == null || texto.isBlank()) {
            return;
        }
        String mensaje = texto.trim();
        esperando = Protocolo.MSG;
        enviar(Protocolo.MSG, contactoActual.idSala + Protocolo.SEPARADOR + Protocolo.codificar(mensaje));
        agregarAConversacion(contactoActual.idSala, "Tú: " + mensaje);
        txtMensaje.clear();
    }

    @FXML
    private void onCerrarSesion() {
        Main.getCliente().quitarObservador(this);
        Main.setUsuarioActual(null);
        Main.cambiarEscena("/vista/login.fxml", "CHAT TAP - Iniciar sesión");
    }

    private void enviar(String operacion, String datos) {
        String linea = Protocolo.aLinea(PaqueteRed.crear(operacion, datos));
        new Thread(() -> Main.getCliente().enviar(linea)).start();
    }

    @Override
    public void alRecibir(PaqueteRed<String> paquete) {
        Platform.runLater(() -> {
            String operacion = paquete.getOperacion();
            if (Protocolo.NUEVO_MENSAJE.equals(operacion)) {
                recibirMensaje(paquete.getDatos());
            } else if (Protocolo.ERROR.equals(operacion)) {
                esperando = "";
                mostrarAlerta(Protocolo.decodificar(paquete.getDatos()));
            } else if (Protocolo.RESPUESTA.equals(operacion)) {
                procesarRespuesta(Protocolo.decodificar(paquete.getDatos()));
            }
        });
    }

    @Override
    public void alDesconectar() {
        Platform.runLater(() -> {
            mostrarAlerta("Se perdió la conexión con el servidor");
            btnEnviar.setDisable(true);
            btnNuevoChat.setDisable(true);
        });
    }

    private void recibirMensaje(String datos) {
        String[] partes = datos.split("\\|", 3);
        if (partes.length < 3) {
            return;
        }
        int idSala = Integer.parseInt(partes[0]);
        String remitente = partes[1];
        String texto = Protocolo.decodificar(partes[2]);
        agregarAConversacion(idSala, remitente + ": " + texto);
    }

    private void procesarRespuesta(String texto) {
        String operacion = esperando;
        esperando = "";

        if (Protocolo.CONTACTOS.equals(operacion)) {
            cargarContactos(texto);
        } else if (Protocolo.USUARIOS.equals(operacion)) {
            mostrarUsuarios(texto);
        } else if (Protocolo.CHAT_DIRECTO.equals(operacion)) {
            abrirChat(texto);
        }
    }

    private void cargarContactos(String texto) {
        contactos.clear();
        if (texto.isBlank()) {
            return;
        }
        for (String item : texto.split(";")) {
            String[] p = item.split(",", 3);
            if (p.length == 3) {
                contactos.add(new Contacto(Integer.parseInt(p[0]), p[1], p[2]));
            }
        }
    }

    private void mostrarUsuarios(String texto) {
        if (texto.isBlank()) {
            mostrarAlerta("No hay otros usuarios registrados.");
            return;
        }

        Map<String, String> opciones = new LinkedHashMap<>();
        for (String item : texto.split(";")) {
            String[] p = item.split(",", 2);
            if (p.length == 2) {
                opciones.put(p[1] + " (" + p[0] + ")", p[0]);
            }
        }

        ChoiceDialog<String> dialogo = new ChoiceDialog<>(opciones.keySet().iterator().next(), opciones.keySet());
        dialogo.setTitle("Nuevo chat");
        dialogo.setHeaderText("Elige con quién quieres chatear");

        Optional<String> eleccion = dialogo.showAndWait();
        eleccion.ifPresent(opcion -> {
            pendienteUsername = opciones.get(opcion);
            pendienteNombre = opcion.substring(0, opcion.lastIndexOf(" ("));
            esperando = Protocolo.CHAT_DIRECTO;
            enviar(Protocolo.CHAT_DIRECTO, Protocolo.codificar(pendienteUsername));
        });
    }

    private void abrirChat(String texto) {
        if (!texto.startsWith("OK|")) {
            mostrarAlerta(texto);
            return;
        }
        int idSala = Integer.parseInt(texto.substring(3));

        Contacto encontrado = null;
        for (Contacto c : contactos) {
            if (c.idSala == idSala) {
                encontrado = c;
            }
        }
        if (encontrado == null) {
            encontrado = new Contacto(idSala, pendienteUsername, pendienteNombre);
            contactos.add(encontrado);
        }
        lstContactos.getSelectionModel().select(encontrado);
    }

    private void agregarAConversacion(int idSala, String linea) {
        String actual = conversaciones.getOrDefault(idSala, "") + linea + "\n";
        conversaciones.put(idSala, actual);
        if (contactoActual != null && contactoActual.idSala == idSala) {
            txtConversacion.setText(actual);
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("CHAT TAP");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static class Contacto {
        private final int idSala;
        private final String username;
        private final String nombre;

        public Contacto(int idSala, String username, String nombre) {
            this.idSala = idSala;
            this.username = username;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }
}