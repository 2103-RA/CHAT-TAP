package app.modelo;

import java.time.LocalDateTime;

public class MensajeFactory {
    private MensajeFactory() { }

    public static Mensaje crear(TipoMensaje tipo, int idSala, String remitente, String contenido) {
        if (tipo == TipoMensaje.TEXTO) {
            return new Mensaje(0, idSala, remitente, contenido, TipoMensaje.TEXTO, LocalDateTime.now());
        }
        if (tipo == TipoMensaje.ARCHIVO) {
            throw new UnsupportedOperationException("Mensajes de tipo ARCHIVO no están soportados en chat directo");
        }
        // Por si se añaden nuevos tipos en el futuro
        throw new IllegalArgumentException("Tipo de mensaje desconocido: " + tipo);
    }
}
