package app.red;

public class PaqueteRed<T> {

    private final String operacion;
    private final T datos;

    private PaqueteRed(String operacion, T datos) {
        this.operacion = operacion;
        this.datos = datos;
    }

    public static <T> PaqueteRed<T> crear(String operacion, T datos) {
        return new PaqueteRed<>(operacion, datos);
    }

    public String getOperacion() {
        return operacion;
    }

    public T getDatos() {
        return datos;
    }

    @Override
    public String toString() {
        return "PaqueteRed{operacion='" + operacion + "', datos=" + datos + "}";
    }
}
