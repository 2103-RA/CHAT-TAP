package app.red;

public interface ObservadorMensajes {

    void alRecibir(PaqueteRed<String> paquete);

    void alDesconectar();
}
