package app.modelo;

import java.time.LocalDateTime;

public class MensajeFactory {
    private MensajeFactory() { }

    public static Mensaje crear(TipoMensaje tipo, int idSala, String remitente, String contenido) {
        if (tipo == TipoMensaje.TEXTO || tipo == TipoMensaje.ARCHIVO) {
            return new Mensaje(0, idSala, remitente, contenido, tipo, LocalDateTime.now());
        }
        // Por si se añaden nuevos tipos en el futuro
        throw new IllegalArgumentException("Tipo de mensaje desconocido: " + tipo);
    }
}
