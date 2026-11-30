package app.red;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class Protocolo {

    public static final String SEPARADOR = "|";
    public static final String LOGIN = "LOGIN";
    public static final String REGISTRO = "REGISTRO";
    public static final String MSG = "MSG";
    public static final String HISTORIAL = "HISTORIAL";
    public static final String RESPUESTA = "RESPUESTA";
    public static final String ERROR = "ERROR";
    public static final String PRUEBA = "PRUEBA";
    public static final String CONTACTOS = "CONTACTOS";
    public static final String USUARIOS = "USUARIOS";
    public static final String CHAT_DIRECTO = "CHAT_DIRECTO";
    public static final String NUEVO_MENSAJE = "NUEVO_MENSAJE";
    public static final String CREAR_GRUPO = "CREAR_GRUPO";
    public static final String NUEVO_GRUPO = "NUEVO_GRUPO";
    public static final String MARCAR_LEIDO = "MARCAR_LEIDO";
    public static final String SUBIR_ARCHIVO = "SUBIR_ARCHIVO";
    public static final String DESCARGAR = "DESCARGAR";
    public static final String NUEVO_ARCHIVO = "NUEVO_ARCHIVO";

    private Protocolo() {
    }

    public static String aLinea(PaqueteRed<String> paquete) {
        return paquete.getOperacion() + SEPARADOR + paquete.getDatos();
    }

    public static PaqueteRed<String> desdeLinea(String linea) {
        if (linea == null || !linea.contains(SEPARADOR)) {
            throw new IllegalArgumentException("La línea no tiene el separador esperado.");
        }
        String[] partes = linea.split("\\|", 2);
        return PaqueteRed.crear(partes[0], partes[1]);
    }

    public static String codificar(String texto) {
        return Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodificar(String base64) {
        byte[] bytes = Base64.getDecoder().decode(base64);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
