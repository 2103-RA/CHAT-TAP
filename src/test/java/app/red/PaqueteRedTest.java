package app.red;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaqueteRedTest {

    @Test
    void crearPaqueteYLeerDatos() {
        PaqueteRed<String> paquete = PaqueteRed.crear("PRUEBA", "hola mundo");

        assertEquals("PRUEBA", paquete.getOperacion());
        assertEquals("hola mundo", paquete.getDatos());
        assertNotNull(paquete.toString());
        assertFalse(paquete.toString().isBlank());
    }
}
