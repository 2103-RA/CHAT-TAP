package app.red;

import app.dao.UsuarioDAO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest {

    private String usuarioPrueba;

    @AfterEach
    void limpiar() {
        if (usuarioPrueba != null) {
            try {
                new UsuarioDAO().eliminar(usuarioPrueba);
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    void registroYLoginFuncionanPorRed() throws Exception {
        usuarioPrueba = "u_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        Servidor servidor = new Servidor();
        Thread hiloServidor = new Thread(() -> {
            try {
                servidor.iniciar(0);
            } catch (IOException ignored) {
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

        Cliente cliente = new Cliente();
        BlockingQueue<PaqueteRed<String>> respuestas = new LinkedBlockingQueue<>();
        cliente.agregarObservador(new ObservadorMensajes() {
            @Override
            public void alRecibir(PaqueteRed<String> paquete) {
                respuestas.offer(paquete);
            }

            @Override
            public void alDesconectar() {
            }
        });

        try {
            cliente.conectar("localhost", puerto);
            cliente.iniciarEscucha();

            String passCod = Protocolo.codificar("clave123");

            // 1. Registro válido
            cliente.enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.REGISTRO, usuarioPrueba + "|Usuario Prueba|" + passCod)));
            PaqueteRed<String> r1 = respuestas.poll(5, TimeUnit.SECONDS);
            assertNotNull(r1);
            assertEquals(Protocolo.RESPUESTA, r1.getOperacion());
            assertTrue(Protocolo.decodificar(r1.getDatos()).startsWith("OK|"));

            // 2. Registro duplicado
            cliente.enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.REGISTRO, usuarioPrueba + "|Usuario Prueba|" + passCod)));
            PaqueteRed<String> r2 = respuestas.poll(5, TimeUnit.SECONDS);
            assertNotNull(r2);
            assertEquals(Protocolo.ERROR, r2.getOperacion());

            // 3. Login correcto
            cliente.enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.LOGIN, usuarioPrueba + "|" + passCod)));
            PaqueteRed<String> r3 = respuestas.poll(5, TimeUnit.SECONDS);
            assertNotNull(r3);
            assertEquals(Protocolo.RESPUESTA, r3.getOperacion());
            assertEquals("OK|Usuario Prueba", Protocolo.decodificar(r3.getDatos()));

            // 4. Login con contraseña incorrecta
            String passMala = Protocolo.codificar("incorrecta");
            cliente.enviar(Protocolo.aLinea(PaqueteRed.crear(Protocolo.LOGIN, usuarioPrueba + "|" + passMala)));
            PaqueteRed<String> r4 = respuestas.poll(5, TimeUnit.SECONDS);
            assertNotNull(r4);
            assertEquals(Protocolo.ERROR, r4.getOperacion());
        } finally {
            cliente.desconectar();
            servidor.detener();
        }
    }
}
