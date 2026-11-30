package app.servicio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Servicio encargado de almacenar y leer archivos en disco.
 * Los archivos se guardan con un nombre UUID para evitar colisiones.
 */
public class GestorArchivos {

    static final String CARPETA = "archivos_recibidos";
    static final long TAMANO_MAXIMO = 2L * 1024 * 1024; // 2 MB

    /**
     * Verifica si el tamaño en bytes está dentro del límite permitido.
     */
    public static boolean tamanoPermitido(long bytes) {
        return bytes > 0 && bytes <= TAMANO_MAXIMO;
    }

    /**
     * Limpia el nombre de archivo eliminando caracteres peligrosos.
     * Quita {@code |}, {@code /}, {@code \} y espacios sobrantes.
     * Si queda vacío, devuelve "archivo". Limita el largo a 100 caracteres.
     */
    public static String limpiarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "archivo";
        }
        String limpio = nombre.replace("|", "")
                .replace("/", "")
                .replace("\\", "")
                .trim()
                .replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            return "archivo";
        }
        if (limpio.length() > 100) {
            limpio = limpio.substring(0, 100);
        }
        return limpio;
    }

    /**
     * Guarda los bytes en disco con un nombre UUID, conservando la extensión original.
     *
     * @param nombreOriginal nombre original del archivo (se usa para extraer extensión)
     * @param datos          bytes del archivo
     * @return nombre del archivo guardado (UUID + extensión)
     * @throws IOException si falla la escritura en disco
     */
    public String guardar(String nombreOriginal, byte[] datos) throws IOException {
        Path carpeta = Path.of(CARPETA);
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf('.'));
        }

        String nombreGuardado = UUID.randomUUID().toString() + extension;
        Path destino = carpeta.resolve(nombreGuardado);
        Files.write(destino, datos);
        return nombreGuardado;
    }

    /**
     * Lee los bytes de un archivo guardado previamente.
     * Rechaza nombres con {@code /}, {@code \} o {@code ..} para evitar
     * que se lean archivos fuera de la carpeta de archivos recibidos.
     *
     * @param nombreGuardado nombre UUID del archivo (sin ruta)
     * @return bytes del archivo
     * @throws IOException si el nombre es inválido o el archivo no existe
     */
    public byte[] leer(String nombreGuardado) throws IOException {
        if (nombreGuardado == null || nombreGuardado.contains("/")
                || nombreGuardado.contains("\\") || nombreGuardado.contains("..")) {
            throw new IOException("Nombre de archivo inválido: " + nombreGuardado);
        }
        Path archivo = Path.of(CARPETA, nombreGuardado);
        if (!Files.exists(archivo)) {
            throw new IOException("Archivo no encontrado: " + nombreGuardado);
        }
        return Files.readAllBytes(archivo);
    }
}
