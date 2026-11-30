package app.controlador;

import app.Main;
import app.red.ObservadorMensajes;
import app.red.PaqueteRed;
import app.red.Protocolo;
import app.servicio.GestorArchivos;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ChatController implements ObservadorMensajes {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @FXML
    private Label lblUsuario;

    @FXML
    private Button btnNuevoChat;

    @FXML
    private Button btnNuevoGrupo;

    @FXML
    private Button btnEnviar;

    @FXML
    private Button btnAdjuntar;

    @FXML
    private Button btnDescargar;

    @FXML
    private ListView<Contacto> lstContactos;

    @FXML
    private TextArea txtConversacion;

    @FXML
    private TextField txtMensaje;

    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private final Map<Integer, String> conversaciones = new HashMap<>();
    private final Map<Integer, List<Archivo>> archivos = new HashMap<>();
    private Contacto contactoActual;
    private int salaHistorialSolicitada = -1;
    private String esperando = "";
    private boolean creandoGrupo = false;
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
                nuevo.noLeidos = 0;
                lstContactos.refresh();
                txtConversacion.setText(conversaciones.getOrDefault(nuevo.idSala, "Cargando historial..."));
                salaHistorialSolicitada = nuevo.idSala;
                esperando = Protocolo.HISTORIAL;
                enviar(Protocolo.HISTORIAL, String.valueOf(nuevo.idSala));
            }
        });

        Main.getCliente().agregarObservador(this);

        esperando = Protocolo.CONTACTOS;
        enviar(Protocolo.CONTACTOS, "");
    }

    @FXML
    private void onNuevoChat() {
        creandoGrupo = false;
        esperando = Protocolo.USUARIOS;
        enviar(Protocolo.USUARIOS, "");
    }

    @FXML
    private void onNuevoGrupo() {
        creandoGrupo = true;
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
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        esperando = Protocolo.MSG;
        enviar(Protocolo.MSG, contactoActual.idSala + Protocolo.SEPARADOR + Protocolo.codificar(mensaje));
        agregarAConversacion(contactoActual.idSala, "[" + fecha + "] Tú: " + mensaje);
        txtMensaje.clear();
    }

    @FXML
    private void onAdjuntar() {
        if (contactoActual == null) {
            mostrarAlerta("Selecciona una conversación antes de adjuntar un archivo.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo para enviar");
        File archivoSeleccionado = fileChooser.showOpenDialog(btnAdjuntar.getScene().getWindow());

        if (archivoSeleccionado == null) {
            return;
        }

        long tamano = archivoSeleccionado.length();
        if (!GestorArchivos.tamanoPermitido(tamano)) {
            mostrarAlerta("El archivo excede el límite de 2 MB (" +
                    String.format("%.2f", tamano / (1024.0 * 1024.0)) + " MB).");
            return;
        }

        int idSala = contactoActual.idSala;
        String nombreOriginal = archivoSeleccionado.getName();

        new Thread(() -> {
            try {
                byte[] bytesArchivo = Files.readAllBytes(archivoSeleccionado.toPath());
                String base64 = Base64.getEncoder().encodeToString(bytesArchivo);
                String nombreCod = Protocolo.codificar(nombreOriginal);

                Platform.runLater(() -> {
                    esperando = Protocolo.SUBIR_ARCHIVO;
                    enviar(Protocolo.SUBIR_ARCHIVO,
                            idSala + Protocolo.SEPARADOR + nombreCod + Protocolo.SEPARADOR + base64);
                    String fecha = LocalDateTime.now().format(FORMATO_FECHA);
                    agregarAConversacion(idSala, "[" + fecha + "] Tú: 📎 " + nombreOriginal);
                });
            } catch (IOException e) {
                Platform.runLater(() -> mostrarAlerta("Error al leer el archivo: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void onDescargar() {
        if (contactoActual == null) {
            mostrarAlerta("Selecciona una conversación primero.");
            return;
        }

        List<Archivo> listaArchivos = archivos.getOrDefault(contactoActual.idSala, List.of());
        if (listaArchivos.isEmpty()) {
            mostrarAlerta("No hay archivos en esta conversación.");
            return;
        }

        Map<String, Archivo> opciones = new LinkedHashMap<>();
        for (Archivo a : listaArchivos) {
            opciones.put(a.nombre + " (#" + a.idMensaje + ")", a);
        }

        ChoiceDialog<String> dialogo = new ChoiceDialog<>(opciones.keySet().iterator().next(), opciones.keySet());
        dialogo.setTitle("Descargar archivo");
        dialogo.setHeaderText("Elige el archivo a descargar");

        Optional<String> eleccion = dialogo.showAndWait();
        eleccion.ifPresent(opcion -> {
            Archivo archivo = opciones.get(opcion);
            esperando = Protocolo.DESCARGAR;
            enviar(Protocolo.DESCARGAR, String.valueOf(archivo.idMensaje));
        });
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
            } else if (Protocolo.NUEVO_GRUPO.equals(operacion)) {
                recibirNuevoGrupo(paquete.getDatos());
            } else if (Protocolo.NUEVO_ARCHIVO.equals(operacion)) {
                recibirArchivo(paquete.getDatos());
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
            btnNuevoGrupo.setDisable(true);
            btnAdjuntar.setDisable(true);
            btnDescargar.setDisable(true);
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
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);

        agregarAConversacion(idSala, "[" + fecha + "] " + remitente + ": " + texto);

        if (contactoActual != null && contactoActual.idSala == idSala) {
            enviar(Protocolo.MARCAR_LEIDO, String.valueOf(idSala));
        } else {
            Contacto encontrado = buscarContactoPorSala(idSala);
            if (encontrado != null) {
                encontrado.noLeidos++;
                lstContactos.refresh();
            } else if (esperando.isEmpty()) {
                esperando = Protocolo.CONTACTOS;
                enviar(Protocolo.CONTACTOS, "");
            }
        }
    }

    private void recibirArchivo(String datos) {
        String[] partes = datos.split("\\|", 4);
        if (partes.length < 4) {
            return;
        }
        int idSala = Integer.parseInt(partes[0]);
        String remitente = partes[1];
        int idMensaje = Integer.parseInt(partes[2]);
        String nombreCodificado = partes[3];
        String nombreOriginal = Protocolo.decodificar(nombreCodificado);

        archivos.computeIfAbsent(idSala, k -> new ArrayList<>())
                .add(new Archivo(idMensaje, nombreOriginal));

        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        agregarAConversacion(idSala, "[" + fecha + "] " + remitente + ": 📎 " + nombreOriginal);

        if (contactoActual != null && contactoActual.idSala == idSala) {
            enviar(Protocolo.MARCAR_LEIDO, String.valueOf(idSala));
        } else {
            Contacto encontrado = buscarContactoPorSala(idSala);
            if (encontrado != null) {
                encontrado.noLeidos++;
                lstContactos.refresh();
            } else if (esperando.isEmpty()) {
                esperando = Protocolo.CONTACTOS;
                enviar(Protocolo.CONTACTOS, "");
            }
        }
    }

    private void recibirNuevoGrupo(String datos) {
        String[] partes = datos.split("\\|", 2);
        if (partes.length < 2) {
            return;
        }
        int idSala = Integer.parseInt(partes[0]);
        String nombreGrupo = Protocolo.decodificar(partes[1]);
        agregarContactoSiNoExiste(idSala, "GRUPO", nombreGrupo, 0);
    }

    private void procesarRespuesta(String texto) {
        String operacion = esperando;
        esperando = "";

        if (Protocolo.CONTACTOS.equals(operacion)) {
            cargarContactos(texto);
        } else if (Protocolo.HISTORIAL.equals(operacion)) {
            cargarHistorial(texto);
        } else if (Protocolo.USUARIOS.equals(operacion)) {
            if (creandoGrupo) {
                mostrarDialogoNuevoGrupo(texto);
            } else {
                mostrarUsuarios(texto);
            }
        } else if (Protocolo.CHAT_DIRECTO.equals(operacion)) {
            abrirChat(texto);
        } else if (Protocolo.CREAR_GRUPO.equals(operacion)) {
            abrirGrupo(texto);
        } else if (Protocolo.DESCARGAR.equals(operacion)) {
            guardarArchivoDescargado(texto);
        }
        // SUBIR_ARCHIVO responde OK|idMensaje, no necesita acción extra
    }

    private void cargarContactos(String texto) {
        int salaSeleccionada = contactoActual != null ? contactoActual.idSala : -1;
        contactos.clear();
        if (texto.isBlank()) {
            return;
        }
        for (String item : texto.split(";")) {
            String[] p = item.split(",", 4);
            if (p.length >= 3) {
                int idSala = Integer.parseInt(p[0]);
                int noLeidos = p.length == 4 ? Integer.parseInt(p[3]) : 0;
                if (idSala == salaSeleccionada) {
                    noLeidos = 0;
                }
                Contacto c = new Contacto(idSala, p[1], p[2], noLeidos);
                contactos.add(c);
                if (idSala == salaSeleccionada) {
                    contactoActual = c;
                }
            }
        }
    }

    private void cargarHistorial(String texto) {
        int idSala = salaHistorialSolicitada;
        if (idSala <= 0) {
            return;
        }

        // Limpiar la lista de archivos de esta sala para reconstruirla
        archivos.put(idSala, new ArrayList<>());

        StringBuilder sb = new StringBuilder();
        if (!texto.isBlank()) {
            for (String item : texto.split(";")) {
                // Nuevo formato: idMensaje,tipo,autor,fecha,contenidoBase64
                String[] p = item.split(",", 5);
                if (p.length == 5) {
                    int idMensaje = Integer.parseInt(p[0]);
                    String tipo = p[1];
                    String autor = p[2];
                    String fecha = p[3];
                    String contenido = Protocolo.decodificar(p[4]);

                    if ("ARCHIVO".equals(tipo)) {
                        // contenido es "nombreOriginal|nombreGuardado"
                        String nombreOriginal = contenido.contains("|")
                                ? contenido.substring(0, contenido.indexOf('|'))
                                : contenido;
                        archivos.get(idSala).add(new Archivo(idMensaje, nombreOriginal));
                        sb.append("[").append(fecha).append("] ")
                                .append(autor).append(": 📎 ")
                                .append(nombreOriginal).append("\n");
                    } else {
                        sb.append("[").append(fecha).append("] ")
                                .append(autor).append(": ")
                                .append(contenido).append("\n");
                    }
                } else if (p.length == 3) {
                    // Compatibilidad: formato viejo autor,fecha,contenidoBase64
                    String autor = p[0];
                    String fecha = p[1];
                    String contenido = Protocolo.decodificar(p[2]);
                    sb.append("[").append(fecha).append("] ")
                            .append(autor).append(": ")
                            .append(contenido).append("\n");
                }
            }
        }
        String historialTexto = sb.toString();
        conversaciones.put(idSala, historialTexto);
        if (contactoActual != null && contactoActual.idSala == idSala) {
            txtConversacion.setText(historialTexto);
            txtConversacion.positionCaret(historialTexto.length());
        }
    }

    private void guardarArchivoDescargado(String texto) {
        // La respuesta viene codificada en Base64 por enviarRespuesta.
        // Al decodificar obtenemos: "nombreOriginal|base64Bytes"
        int separadorIdx = texto.indexOf('|');
        if (separadorIdx < 0) {
            mostrarAlerta("Respuesta de descarga inválida.");
            return;
        }

        String nombreOriginal = texto.substring(0, separadorIdx);
        String base64Bytes = texto.substring(separadorIdx + 1);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar archivo");
        fileChooser.setInitialFileName(nombreOriginal);
        File destino = fileChooser.showSaveDialog(btnDescargar.getScene().getWindow());

        if (destino == null) {
            return;
        }

        try {
            byte[] bytesArchivo = Base64.getDecoder().decode(base64Bytes);
            Files.write(destino.toPath(), bytesArchivo);
            mostrarInfo("Archivo guardado en: " + destino.getAbsolutePath());
        } catch (Exception e) {
            mostrarAlerta("Error al guardar el archivo: " + e.getMessage());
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

    private void mostrarDialogoNuevoGrupo(String texto) {
        if (texto.isBlank()) {
            mostrarAlerta("No hay otros usuarios registrados para crear un grupo.");
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo grupo");
        dialogo.setHeaderText("Escribe el nombre del grupo y selecciona los integrantes");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtNombreGrupo = new TextField();
        txtNombreGrupo.setPromptText("Nombre del grupo");

        VBox listaChecks = new VBox(6);
        List<CheckBox> checkBoxes = new ArrayList<>();
        for (String item : texto.split(";")) {
            String[] p = item.split(",", 2);
            if (p.length == 2) {
                CheckBox cb = new CheckBox(p[1] + " (" + p[0] + ")");
                cb.setUserData(p[0]);
                checkBoxes.add(cb);
                listaChecks.getChildren().add(cb);
            }
        }

        ScrollPane scroll = new ScrollPane(listaChecks);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(160);

        VBox contenido = new VBox(10, new Label("Nombre:"), txtNombreGrupo, new Label("Integrantes:"), scroll);
        contenido.setPadding(new Insets(10));
        dialogo.getDialogPane().setContent(contenido);

        Optional<ButtonType> resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String nombreGrupo = txtNombreGrupo.getText().trim();
            List<String> seleccionados = new ArrayList<>();
            for (CheckBox cb : checkBoxes) {
                if (cb.isSelected()) {
                    seleccionados.add((String) cb.getUserData());
                }
            }

            if (nombreGrupo.isEmpty()) {
                mostrarAlerta("Debes escribir un nombre para el grupo.");
                return;
            }
            if (seleccionados.isEmpty()) {
                mostrarAlerta("Debes seleccionar al menos un integrante.");
                return;
            }

            String datos = Protocolo.codificar(nombreGrupo) + Protocolo.SEPARADOR + String.join(",", seleccionados);
            esperando = Protocolo.CREAR_GRUPO;
            enviar(Protocolo.CREAR_GRUPO, datos);
        }
    }

    private void abrirChat(String texto) {
        if (!texto.startsWith("OK|")) {
            mostrarAlerta(texto);
            return;
        }
        int idSala = Integer.parseInt(texto.substring(3));
        Contacto encontrado = agregarContactoSiNoExiste(idSala, pendienteUsername, pendienteNombre, 0);
        lstContactos.getSelectionModel().select(encontrado);
    }

    private void abrirGrupo(String texto) {
        if (!texto.startsWith("OK|")) {
            mostrarAlerta(texto);
            return;
        }
        String[] partes = texto.split("\\|", 3);
        if (partes.length < 3) {
            return;
        }
        int idSala = Integer.parseInt(partes[1]);
        String nombreGrupo = partes[2];
        Contacto encontrado = agregarContactoSiNoExiste(idSala, "GRUPO", nombreGrupo, 0);
        lstContactos.getSelectionModel().select(encontrado);
    }

    private Contacto buscarContactoPorSala(int idSala) {
        for (Contacto c : contactos) {
            if (c.idSala == idSala) {
                return c;
            }
        }
        return null;
    }

    private Contacto agregarContactoSiNoExiste(int idSala, String username, String nombre, int noLeidos) {
        Contacto existente = buscarContactoPorSala(idSala);
        if (existente != null) {
            return existente;
        }
        Contacto nuevo = new Contacto(idSala, username, nombre, noLeidos);
        contactos.add(nuevo);
        return nuevo;
    }

    private void agregarAConversacion(int idSala, String linea) {
        String actual = conversaciones.getOrDefault(idSala, "") + linea + "\n";
        conversaciones.put(idSala, actual);
        if (contactoActual != null && contactoActual.idSala == idSala) {
            txtConversacion.setText(actual);
            txtConversacion.positionCaret(actual.length());
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("CHAT TAP");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("CHAT TAP");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private static class Archivo {
        final int idMensaje;
        final String nombre;

        Archivo(int idMensaje, String nombre) {
            this.idMensaje = idMensaje;
            this.nombre = nombre;
        }
    }

    public static class Contacto {
        private final int idSala;
        private final String username;
        private final String nombre;
        private int noLeidos;

        public Contacto(int idSala, String username, String nombre, int noLeidos) {
            this.idSala = idSala;
            this.username = username;
            this.nombre = nombre;
            this.noLeidos = noLeidos;
        }

        @Override
        public String toString() {
            return noLeidos > 0 ? nombre + " (" + noLeidos + ")" : nombre;
        }
    }
}
