package app.red;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Comparator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test de integración de la Fase 11: un cliente sube un archivo,
 * el otro lo descarga y se compara byte por byte con el original.
 */
class ArchivosTest {

    private Servidor servidor;
    private Cliente clienteA;
    private Cliente clienteB;
    private int puerto;

    // Usuarios de prueba
    private static final String USER_A = "arch_test_a";
    private static final String USER_B = "arch_test_b";
    private static final String PASS = "clave123";

    @BeforeEach
    void arrancar() throws Exception {
        servidor = new Servidor();
        Thread hilo = new Thread(() -> {
            try {
                servidor.iniciar(0);
            } catch (IOException ignored) {
            }
        });
        hilo.setDaemon(true);
        hilo.start();

        long limite = System.currentTimeMillis() + 3000;
        while (servidor.getPuerto() <= 0 && System.currentTimeMillis() < limite) {
            Thread.sleep(20);
        }
        puerto = servidor.getPuerto();
        assertTrue(puerto > 0);

        clienteA = new Cliente();
        clienteB = new Cliente();
        clienteA.conectar("localhost", puerto);
        clienteB.conectar("localhost", puerto);
        clienteA.iniciarEscucha();
        clienteB.iniciarEscucha();

        // Registrar usuarios
        enviarYEsperar(clienteA, Protocolo.REGISTRO,
                USER_A + "|Test A|" + Protocolo.codificar(PASS));
        enviarYEsperar(clienteB, Protocolo.REGISTRO,
                USER_B + "|Test B|" + Protocolo.codificar(PASS));

        // Login
        enviarYEsperar(clienteA, Protocolo.LOGIN,
                USER_A + "|" + Protocolo.codificar(PASS));
        enviarYEsperar(clienteB, Protocolo.LOGIN,
                USER_B + "|" + Protocolo.codificar(PASS));
    }

    @AfterEach
    void limpiar() throws IOException {
        clienteA.desconectar();
        clienteB.desconectar();
        servidor.detener();

        // Limpiar archivos creados
        Path carpeta = Path.of("archivos_recibidos");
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
    void clienteSubeArchivoYOtroLoDescargaIgual() throws Exception {
        // 1. Crear chat directo
        String respChat = enviarYEsperar(clienteA, Protocolo.CHAT_DIRECTO,
                Protocolo.codificar(USER_B));
        assertTrue(respChat.startsWith("OK|"), "Esperaba OK al crear chat: " + respChat);
        int idSala = Integer.parseInt(respChat.substring(3));

        // 2. Preparar archivo de prueba (contenido binario arbitrario)
        byte[] contenidoOriginal = new byte[256];
        for (int i = 0; i < contenidoOriginal.length; i++) {
            contenidoOriginal[i] = (byte) i;
        }
        String nombreArchivo = "test_datos.bin";
        String base64 = Base64.getEncoder().encodeToString(contenidoOriginal);
        String nombreCod = Protocolo.codificar(nombreArchivo);

        // 3. Cliente B escucha la notificación NUEVO_ARCHIVO
        CountDownLatch notificacion = new CountDownLatch(1);
        AtomicReference<String> archivoRecibido = new AtomicReference<>();
        clienteB.agregarObservador(new ObservadorMensajes() {
            @Override
            public void alRecibir(PaqueteRed<String> paquete) {
                if (Protocolo.NUEVO_ARCHIVO.equals(paquete.getOperacion())) {
                    archivoRecibido.set(paquete.getDatos());
                    notificacion.countDown();
                }
            }

            @Override
            public void alDesconectar() {
            }
        });

        // 4. Cliente A sube el archivo
        String respSubida = enviarYEsperar(clienteA, Protocolo.SUBIR_ARCHIVO,
                idSala + "|" + nombreCod + "|" + base64);
        assertTrue(respSubida.startsWith("OK|"), "Esperaba OK al subir: " + respSubida);
        int idMensaje = Integer.parseInt(respSubida.substring(3));
        assertTrue(idMensaje > 0);

        // 5. Esperar que B reciba la notificación
        assertTrue(notificacion.await(5, TimeUnit.SECONDS), "B no recibió NUEVO_ARCHIVO");
        assertNotNull(archivoRecibido.get());

        // 6. Cliente B descarga el archivo
        String respDescarga = enviarYEsperar(clienteB, Protocolo.DESCARGAR,
                String.valueOf(idMensaje));
        int sep = respDescarga.indexOf('|');
        assertTrue(sep > 0, "Respuesta de descarga inválida: " + respDescarga);
        String nombreDesc = respDescarga.substring(0, sep);
        String base64Desc = respDescarga.substring(sep + 1);

        assertEquals(nombreArchivo, nombreDesc);

        byte[] contenidoDescargado = Base64.getDecoder().decode(base64Desc);
        assertArrayEquals(contenidoOriginal, contenidoDescargado,
                "El archivo descargado no es idéntico al original");
    }

    @Test
    void archivoMayorA2MbEsRechazado() throws Exception {
        // Crear chat directo
        String respChat = enviarYEsperar(clienteA, Protocolo.CHAT_DIRECTO,
                Protocolo.codificar(USER_B));
        int idSala = Integer.parseInt(respChat.substring(3));

        // Archivo de 3 MB (supera el límite)
        byte[] grande = new byte[3 * 1024 * 1024];
        String base64 = Base64.getEncoder().encodeToString(grande);
        String nombreCod = Protocolo.codificar("grande.bin");

        String resp = enviarYEsperarError(clienteA, Protocolo.SUBIR_ARCHIVO,
                idSala + "|" + nombreCod + "|" + base64);
        assertNotNull(resp, "Se esperaba un error por exceso de tamaño");
        assertTrue(resp.contains("2 MB"), "El error debe mencionar el límite: " + resp);
    }

    // ---- Helpers ----

    private String enviarYEsperar(Cliente cliente, String op, String datos) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> resultado = new AtomicReference<>();

        ObservadorMensajes obs = new ObservadorMensajes() {
            @Override
            public void alRecibir(PaqueteRed<String> paquete) {
                if (Protocolo.RESPUESTA.equals(paquete.getOperacion())) {
                    resultado.set(Protocolo.decodificar(paquete.getDatos()));
                    latch.countDown();
                } else if (Protocolo.ERROR.equals(paquete.getOperacion())) {
                    resultado.set("ERROR:" + Protocolo.decodificar(paquete.getDatos()));
                    latch.countDown();
                }
            }

            @Override
            public void alDesconectar() {
            }
        };
        cliente.agregarObservador(obs);

        String linea = Protocolo.aLinea(PaqueteRed.crear(op, datos));
        cliente.enviar(linea);
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout esperando respuesta de " + op);
        cliente.quitarObservador(obs);
        return resultado.get();
    }

    private String enviarYEsperarError(Cliente cliente, String op, String datos) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> resultado = new AtomicReference<>();

        ObservadorMensajes obs = new ObservadorMensajes() {
            @Override
            public void alRecibir(PaqueteRed<String> paquete) {
                if (Protocolo.ERROR.equals(paquete.getOperacion())) {
                    resultado.set(Protocolo.decodificar(paquete.getDatos()));
                    latch.countDown();
                }
            }

            @Override
            public void alDesconectar() {
            }
        };
        cliente.agregarObservador(obs);

        String linea = Protocolo.aLinea(PaqueteRed.crear(op, datos));
        cliente.enviar(linea);
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout esperando error de " + op);
        cliente.quitarObservador(obs);
        return resultado.get();
    }
}
