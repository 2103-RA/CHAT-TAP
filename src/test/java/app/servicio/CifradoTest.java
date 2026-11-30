package app.servicio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CifradoTest {

    @Test
    void hashSha1EsDeterministaYHexadecimal() {
        String hash1 = Cifrado.hashSha1("secreto123");
        String hash2 = Cifrado.hashSha1("secreto123");
        String hashDistinto = Cifrado.hashSha1("otro123");

        assertEquals(hash1, hash2);
        assertNotEquals(hash1, hashDistinto);
        assertEquals(40, hash1.length());
        assertTrue(hash1.matches("[0-9a-f]{40}"));
    }

    @Test
    void cifrarYDescifrarAesDevuelveTextoOriginal() {
        String original = "Hola equipo, probando cifrado AES con acentos: áéíóú ñ!";
        String cifrado = Cifrado.cifrarAes(original);
        String descifrado = Cifrado.descifrarAes(cifrado);

        assertNotEquals(original, cifrado);
        assertFalse(cifrado.contains("|"));
        assertEquals(original, descifrado);
    }

    @Test
    void cifrarYDescifrarAesConservaEmojisCompletos() {
        String conEmojis = "Listo el proyecto ✅";
        String cifrado = Cifrado.cifrarAes(conEmojis);
        String descifrado = Cifrado.descifrarAes(cifrado);

        assertEquals(conEmojis, descifrado);
    }

    @Test
    void cifrarMismoTextoProduceSalidaBase64ValidaYDistintaPorIv() {
        String texto = "Mensaje repetido";
        String c1 = Cifrado.cifrarAes(texto);
        String c2 = Cifrado.cifrarAes(texto);

        assertNotEquals(c1, c2);
        assertEquals(texto, Cifrado.descifrarAes(c1));
        assertEquals(texto, Cifrado.descifrarAes(c2));
    }
}