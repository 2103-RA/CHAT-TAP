package app.modelo;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ModeloTest {

    @Test
    void salaNoGrupalEsChatDirecto() {
        Sala sala = new Sala(1, null, false, "emi", LocalDateTime.now());
        assertTrue(sala.esChatDirecto());
        assertNull(sala.getNombre());
    }

    @Test
    void salaGrupalNoEsChatDirecto() {
        Sala grupo = new Sala(2, "Equipo TAP", true, "emi", LocalDateTime.now());
        assertFalse(grupo.esChatDirecto());
        assertEquals("Equipo TAP", grupo.getNombre());
    }

    @Test
    void salaAgregaMiembrosSinDuplicados() {
        Sala grupo = new Sala(3, "Estudio", true, "emi", LocalDateTime.now());
        Usuario u1 = new Usuario("emi", "Emiliano", "hash1", LocalDateTime.now());
        Usuario u2 = new Usuario("emi", "Emiliano", "hash1", LocalDateTime.now());

        grupo.agregarMiembro(u1);
        grupo.agregarMiembro(u2);

        assertEquals(1, grupo.getMiembros().size());
    }

    @Test
    void resultadoFalloDevuelveExitoFalseYMensajeError() {
        Resultado<String> res = Resultado.fallo("x");
        assertFalse(res.exito());
        assertEquals("x", res.getError());
        assertNull(res.getValor());
    }

    @Test
    void resultadoOkDevuelveExitoTrueYValor() {
        Usuario u = new Usuario("emi", "Emiliano", "abc123", LocalDateTime.now());
        Resultado<Usuario> res = Resultado.ok(u);

        assertTrue(res.exito());
        assertEquals(u, res.getValor());
        assertNull(res.getError());
    }

    @Test
    void mensajeConservaTipoYDatos() {
        LocalDateTime ahora = LocalDateTime.now();
        Mensaje msg = new Mensaje(10, 1, "emi", "Hola", TipoMensaje.TEXTO, ahora);

        assertEquals(10, msg.getIdMensaje());
        assertEquals(1, msg.getIdSala());
        assertEquals("emi", msg.getRemitenteUsername());
        assertEquals("Hola", msg.getContenido());
        assertEquals(TipoMensaje.TEXTO, msg.getTipo());
        assertEquals(ahora, msg.getFechaEnvio());
    }
}