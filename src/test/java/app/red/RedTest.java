package app.red;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RedTest {

    @Test
    void dosClientesSeConectanYClienteARecibeRespuestaEnMayusculas() throws Exception {
        Servidor servidor = new Servidor();
        Thread hiloServidor = new Thread(() -> {
            try {
                servidor.iniciar(0);
            } catch (IOException e) {
                // Servidor detenido
            }
        });
        hiloServidor.setDaemon(true);
        hiloServidor.start();

        long limite = System.currentTimeMillis() + 3000;
        while (servidor.getPuerto() <= 0 && System.currentTimeMillis() < limite) {
            Thread.sleep(20);
        }
        int puerto = servidor.getPuerto();
        assertTrue(puerto > 0);

        Cliente clienteA = new Cliente();
        Cliente clienteB = new Cliente();

        CountDownLatch respuestaRecibida = new CountDownLatch(1);
        AtomicReference<PaqueteRed<String>> paqueteRecibido = new AtomicReference<>();

        clienteA.agregarObservador(new ObservadorMensajes() {
            @Override
            public void alRecibir(PaqueteRed<String> paquete) {
                paqueteRecibido.set(paquete);
                respuestaRecibida.countDown();
            }

            @Override
            public void alDesconectar() {
            }
        });

        try {
            clienteA.conectar("localhost", puerto);
            clienteB.conectar("localhost", puerto);
            clienteA.iniciarEscucha();
            clienteB.iniciarEscucha();

            String mensaje = "hola | mundo 🚀";
            String linea = Protocolo.aLinea(PaqueteRed.crear(Protocolo.PRUEBA, Protocolo.codificar(mensaje)));
            clienteA.enviar(linea);

            assertTrue(respuestaRecibida.await(5, TimeUnit.SECONDS));
            assertNotNull(paqueteRecibido.get());
            assertEquals(Protocolo.RESPUESTA, paqueteRecibido.get().getOperacion());
            assertEquals("HOLA | MUNDO 🚀", Protocolo.decodificar(paqueteRecibido.get().getDatos()));
        } finally {
            clienteA.desconectar();
            clienteB.desconectar();
            servidor.detener();
        }
    }
}
