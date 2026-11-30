package app.servicio;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

/**
 * Utilidad de seguridad encargada del hash SHA-1 para contraseñas
 * y del cifrado simétrico AES con codificación Base64 para mensajes.
 */
public final class Cifrado {

    private static final String ARCHIVO_CONFIG = "config.properties";
    private static final String PROPIEDAD_CLAVE_AES = "aes.key";
    private static final String TRANSFORMACION_AES = "AES/CBC/PKCS5Padding";
    private static final int TAMANO_IV = 16;

    private Cifrado() {
    }

    public static String hashSha1(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El texto para hash SHA-1 no puede ser nulo.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular el hash SHA-1.", e);
        }
    }

    public static String cifrarAes(String textoPlano) {
        if (textoPlano == null) {
            throw new IllegalArgumentException("El texto a cifrar no puede ser nulo.");
        }
        try {
            SecretKeySpec clave = cargarClaveAes();
            byte[] iv = new byte[TAMANO_IV];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMACION_AES);
            cipher.init(Cipher.ENCRYPT_MODE, clave, new IvParameterSpec(iv));
            byte[] cifrado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));

            byte[] combinado = new byte[TAMANO_IV + cifrado.length];
            System.arraycopy(iv, 0, combinado, 0, TAMANO_IV);
            System.arraycopy(cifrado, 0, combinado, TAMANO_IV, cifrado.length);

            return Base64.getEncoder().encodeToString(combinado);
        } catch (Exception e) {
            throw new IllegalStateException("Error al cifrar el mensaje con AES.", e);
        }
    }

    public static String descifrarAes(String textoBase64) {
        if (textoBase64 == null || textoBase64.isBlank()) {
            throw new IllegalArgumentException("El texto en Base64 no puede estar vacío.");
        }
        try {
            byte[] combinado = Base64.getDecoder().decode(textoBase64);
            if (combinado.length <= TAMANO_IV) {
                throw new IllegalArgumentException("El texto cifrado no tiene un formato válido.");
            }

            byte[] iv = new byte[TAMANO_IV];
            byte[] cifrado = new byte[combinado.length - TAMANO_IV];
            System.arraycopy(combinado, 0, iv, 0, TAMANO_IV);
            System.arraycopy(combinado, TAMANO_IV, cifrado, 0, cifrado.length);

            SecretKeySpec clave = cargarClaveAes();
            Cipher cipher = Cipher.getInstance(TRANSFORMACION_AES);
            cipher.init(Cipher.DECRYPT_MODE, clave, new IvParameterSpec(iv));

            byte[] descifrado = cipher.doFinal(cifrado);
            return new String(descifrado, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Error al descifrar el mensaje con AES.", e);
        }
    }

    private static SecretKeySpec cargarClaveAes() {
        Properties props = new Properties();
        Path rutaLocal = Path.of(ARCHIVO_CONFIG);

        try {
            if (Files.exists(rutaLocal)) {
                try (InputStream in = Files.newInputStream(rutaLocal)) {
                    props.load(in);
                }
            } else {
                try (InputStream in = Cifrado.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIG)) {
                    if (in == null) {
                        throw new IllegalStateException(
                                "No se encontró " + ARCHIVO_CONFIG + ". Copia config.example.properties como config.properties.");
                    }
                    props.load(in);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer " + ARCHIVO_CONFIG + ".", e);
        }

        String claveTexto = props.getProperty(PROPIEDAD_CLAVE_AES);
        if (claveTexto == null || claveTexto.isBlank()) {
            throw new IllegalStateException("Falta la propiedad '" + PROPIEDAD_CLAVE_AES + "' en " + ARCHIVO_CONFIG + ".");
        }

        byte[] claveBytes = claveTexto.trim().getBytes(StandardCharsets.UTF_8);
        if (claveBytes.length != 16 && claveBytes.length != 24 && claveBytes.length != 32) {
            throw new IllegalStateException(
                    "La clave AES debe medir exactamente 16, 24 o 32 bytes (actual: " + claveBytes.length + ").");
        }
        return new SecretKeySpec(claveBytes, "AES");
    }
}