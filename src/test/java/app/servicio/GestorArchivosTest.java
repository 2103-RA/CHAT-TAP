package app.servicio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class GestorArchivosTest {

    private final GestorArchivos gestor = new GestorArchivos();

    @AfterEach
    void limpiar() throws IOException {
        Path carpeta = Path.of(GestorArchivos.CARPETA);
        if (Files.exists(carpeta)) {
            Files.walk(carpeta)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    @Test
    void tamanoPermitidoAceptaDentroDeLimite() {
        assertTrue(GestorArchivos.tamanoPermitido(1));
        assertTrue(GestorArchivos.tamanoPermitido(2L * 1024 * 1024));
    }

    @Test
    void tamanoPermitidoRechazaCeroNegativoYExceso() {
        assertFalse(GestorArchivos.tamanoPermitido(0));
        assertFalse(GestorArchivos.tamanoPermitido(-1));
        assertFalse(GestorArchivos.tamanoPermitido(2L * 1024 * 1024 + 1));
    }

    @Test
    void limpiarNombreEliminaCaracteresProhibidos() {
        assertEquals("foto.png", GestorArchivos.limpiarNombre("foto.png"));
        assertEquals("fotopng", GestorArchivos.limpiarNombre("foto|png"));
        assertEquals("fotopng", GestorArchivos.limpiarNombre("foto/png"));
        assertEquals("fotopng", GestorArchivos.limpiarNombre("foto\\png"));
    }

    @Test
    void limpiarNombreDevuelveArchivoSiVacio() {
        assertEquals("archivo", GestorArchivos.limpiarNombre(null));
        assertEquals("archivo", GestorArchivos.limpiarNombre("   "));
        assertEquals("archivo", GestorArchivos.limpiarNombre("|||"));
    }

    @Test
    void limpiarNombreLimitaA100Caracteres() {
        String largo = "a".repeat(200) + ".txt";
        String resultado = GestorArchivos.limpiarNombre(largo);
        assertTrue(resultado.length() <= 100);
    }

    @Test
    void guardarYLeerDevuelveMismosBytes() throws IOException {
        byte[] datos = "Contenido de prueba 🚀".getBytes();
        String nombre = gestor.guardar("prueba.txt", datos);

        assertNotNull(nombre);
        assertTrue(nombre.endsWith(".txt"));

        byte[] leidos = gestor.leer(nombre);
        assertArrayEquals(datos, leidos);
    }

    @Test
    void guardarConservaExtension() throws IOException {
        byte[] datos = new byte[]{1, 2, 3};
        String nombre = gestor.guardar("imagen.png", datos);
        assertTrue(nombre.endsWith(".png"));
    }

    @Test
    void guardarSinExtensionFunciona() throws IOException {
        byte[] datos = new byte[]{4, 5, 6};
        String nombre = gestor.guardar("archivo_sin_ext", datos);
        assertNotNull(nombre);
        assertFalse(nombre.contains("."));
    }

    @Test
    void leerRechazaNombresConRuta() {
        assertThrows(IOException.class, () -> gestor.leer("../etc/passwd"));
        assertThrows(IOException.class, () -> gestor.leer("sub/archivo.txt"));
        assertThrows(IOException.class, () -> gestor.leer("sub\\archivo.txt"));
        assertThrows(IOException.class, () -> gestor.leer(null));
    }

    @Test
    void leerArchivoInexistenteLanzaExcepcion() {
        assertThrows(IOException.class, () -> gestor.leer("no-existe-uuid.txt"));
    }
}
