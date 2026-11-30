package app.dao;

import app.modelo.Mensaje;
import app.modelo.Sala;
import app.modelo.TipoMensaje;
import app.modelo.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DaoTest {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final SalaDAO salaDAO = new SalaDAO();
    private final MensajeDAO mensajeDAO = new MensajeDAO();

    private Integer idSalaPrueba;

    @AfterEach
    void limpiarDatosPrueba() throws SQLException {
        if (idSalaPrueba != null) {
            salaDAO.eliminar(idSalaPrueba);
            idSalaPrueba = null;
        }
        usuarioDAO.eliminar("test_emi_1");
        usuarioDAO.eliminar("test_emi_2");
    }

    @Test
    void singletonDevuelveMismaInstanciaYConecta() throws SQLException {
        Conexion c1 = Conexion.getInstancia();
        Conexion c2 = Conexion.getInstancia();

        assertSame(c1, c2);
        try (Connection conn = c1.nuevaConexion()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    void crudCompletoUsuarioSalaYMensaje() throws SQLException {
        Usuario u1 = usuarioDAO.guardar(new Usuario(
                "test_emi_1", "Emi Uno", "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3", LocalDateTime.now()));
        Usuario u2 = usuarioDAO.guardar(new Usuario(
                "test_emi_2", "Emi Dos", "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3", LocalDateTime.now()));

        assertTrue(usuarioDAO.existeUsername(u1.getUsername()));
        assertTrue(usuarioDAO.autenticar("test_emi_1", "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3").isPresent());

        Sala sala = salaDAO.guardar(new Sala(0, null, false, u1.getUsername(), LocalDateTime.now()));
        idSalaPrueba = sala.getIdSala();
        assertTrue(idSalaPrueba > 0);

        salaDAO.agregarMiembro(idSalaPrueba, u1.getUsername());
        salaDAO.agregarMiembro(idSalaPrueba, u2.getUsername());

        Optional<Sala> directa = salaDAO.buscarChatDirecto(u1.getUsername(), u2.getUsername());
        assertTrue(directa.isPresent());
        assertEquals(idSalaPrueba, directa.get().getIdSala());

        Mensaje msg = mensajeDAO.guardar(new Mensaje(
                0, idSalaPrueba, u1.getUsername(), "Hola desde JUnit 🚀", TipoMensaje.TEXTO, LocalDateTime.now()));
        assertTrue(msg.getIdMensaje() > 0);

        List<Mensaje> historial = mensajeDAO.listarPorSala(idSalaPrueba);
        assertEquals(1, historial.size());
        assertEquals("Hola desde JUnit 🚀", historial.get(0).getContenido());
    }
}