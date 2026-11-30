package app.servicio;

import app.dao.SalaDAO;
import app.dao.UsuarioDAO;
import app.modelo.Mensaje;
import app.modelo.Resultado;
import app.modelo.Sala;
import app.modelo.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiciosTest {

    private final AutenticacionService authService = new AutenticacionService();
    private final ChatService chatService = new ChatService();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final SalaDAO salaDAO = new SalaDAO();

    private final List<Integer> salasCreadas = new ArrayList<>();

    @AfterEach
    void limpiar() throws SQLException {
        for (Integer id : salasCreadas) {
            salaDAO.eliminar(id);
        }
        salasCreadas.clear();
        usuarioDAO.eliminar("srv_user_a");
        usuarioDAO.eliminar("srv_user_b");
    }

    @Test
    void registrarValidaCamposVaciosFormatoYDuplicados() {
        assertFalse(authService.registrar("", "Emi", "1234").exito());
        assertFalse(authService.registrar("user con espacios", "Emi", "1234").exito());
        assertFalse(authService.registrar("srv_user_a", "Emi", "12").exito());

        Resultado<Usuario> primero = authService.registrar("srv_user_a", "Emi A", "clave123");
        assertTrue(primero.exito());

        // Prueba obligatoria: registrar el mismo username dos veces debe fallar
        Resultado<Usuario> duplicado = authService.registrar("srv_user_a", "Otro Nombre", "otra123");
        assertFalse(duplicado.exito());
    }

    @Test
    void iniciarSesionValidaCredenciales() {
        authService.registrar("srv_user_a", "Emi A", "clave123");

        assertFalse(authService.iniciarSesion("srv_user_a", "incorrecta").exito());
        assertFalse(authService.iniciarSesion("no_existe", "clave123").exito());
        assertTrue(authService.iniciarSesion("srv_user_a", "clave123").exito());
    }

    @Test
    void chatDirectoGrupoYMensajesCifradosFuncionan() {
        authService.registrar("srv_user_a", "Emi A", "clave123");
        authService.registrar("srv_user_b", "Emi B", "clave123");

        // Error: chat consigo mismo
        assertFalse(chatService.obtenerOCrearChatDirecto("srv_user_a", "srv_user_a").exito());

        // Crea chat directo y al repetir devuelve el mismo ID
        Resultado<Sala> s1 = chatService.obtenerOCrearChatDirecto("srv_user_a", "srv_user_b");
        Resultado<Sala> s2 = chatService.obtenerOCrearChatDirecto("srv_user_b", "srv_user_a");
        assertTrue(s1.exito());
        assertTrue(s2.exito());
        assertEquals(s1.getValor().getIdSala(), s2.getValor().getIdSala());
        salasCreadas.add(s1.getValor().getIdSala());

        // Error: grupo sin nombre
        assertFalse(chatService.crearGrupo("srv_user_a", "   ", List.of("srv_user_b")).exito());

        // Grupo válido
        Resultado<Sala> grupo = chatService.crearGrupo("srv_user_a", "Equipo TAP", List.of("srv_user_b"));
        assertTrue(grupo.exito());
        salasCreadas.add(grupo.getValor().getIdSala());

        // Error: mensaje vacío
        assertFalse(chatService.enviarMensaje(s1.getValor().getIdSala(), "srv_user_a", "   ").exito());

        // Enviar mensaje (se cifra en BD) y consultar historial (regresa descifrado)
        String textoOriginal = "Probando servicio con emojis 🚀🔥";
        Resultado<Mensaje> enviado = chatService.enviarMensaje(s1.getValor().getIdSala(), "srv_user_a", textoOriginal);
        assertTrue(enviado.exito());

        Resultado<List<Mensaje>> historial = chatService.historial(s1.getValor().getIdSala(), "srv_user_a");
        assertTrue(historial.exito());
        assertEquals(1, historial.getValor().size());
        assertEquals(textoOriginal, historial.getValor().get(0).getContenido());
    }

    @Test
    void usuarioNoMiembroNoPuedeEnviarNiLeerMensajes() {
        authService.registrar("srv_user_a", "Emi A", "clave123");
        authService.registrar("srv_user_b", "Emi B", "clave123");
        authService.registrar("srv_user_c", "Emi C", "clave123");

        Resultado<Sala> sala = chatService.obtenerOCrearChatDirecto("srv_user_a", "srv_user_b");
        assertTrue(sala.exito());
        int idSala = sala.getValor().getIdSala();
        salasCreadas.add(idSala);

        Resultado<Mensaje> envioNoMiembro = chatService.enviarMensaje(idSala, "srv_user_c", "Hola");
        assertFalse(envioNoMiembro.exito());

        Resultado<List<Mensaje>> lecturaNoMiembro = chatService.historial(idSala, "srv_user_c");
        assertFalse(lecturaNoMiembro.exito());
    }
}