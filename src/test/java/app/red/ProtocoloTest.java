package app.red;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocoloTest {

    @Test
    void aLineaYDesdeLineaSonInversos() {
        PaqueteRed<String> original = PaqueteRed.crear(Protocolo.PRUEBA, "datos|con|barras");
        String linea = Protocolo.aLinea(original);
        PaqueteRed<String> reconstruido = Protocolo.desdeLinea(linea);

        assertEquals(original.getOperacion(), reconstruido.getOperacion());
        assertEquals(original.getDatos(), reconstruido.getDatos());
    }

    @Test
    void codificarYDecodificarConservanBarrasYEmojis() {
        String texto = "Hola | mundo 🚀🔥 | fin";
        String codificado = Protocolo.codificar(texto);
        String decodificado = Protocolo.decodificar(codificado);

        assertFalse(codificado.contains(Protocolo.SEPARADOR));
        assertEquals(texto, decodificado);
    }

    @Test
    void desdeLineaSinSeparadorLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Protocolo.desdeLinea("SIN_SEPARADOR"));
    }
}
