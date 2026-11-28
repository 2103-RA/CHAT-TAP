package app.modelo;

/**
 * Contenedor genérico que encapsula el resultado de una operación del sistema,
 * indicando si fue exitosa junto con el valor devuelto o el mensaje de error.
 *
 * @param <T> tipo de dato devuelto cuando la operación tiene éxito
 */
public class Resultado<T> {

    private final boolean exito;
    private final T valor;
    private final String error;

    private Resultado(boolean exito, T valor, String error) {
        this.exito = exito;
        this.valor = valor;
        this.error = error;
    }

    /**
     * Crea un resultado exitoso con el valor indicado.
     *
     * @param valor dato devuelto por la operación
     * @param <T>   tipo del dato
     * @return instancia de {@code Resultado} en estado exitoso
     */
    public static <T> Resultado<T> ok(T valor) {
        return new Resultado<>(true, valor, null);
    }

    /**
     * Crea un resultado fallido con una descripción del error.
     *
     * @param mensaje explicación del error ocurrido
     * @param <T>     tipo esperado por el llamador
     * @return instancia de {@code Resultado} en estado fallido
     */
    public static <T> Resultado<T> fallo(String mensaje) {
        return new Resultado<>(false, null, mensaje);
    }

    public boolean exito() {
        return exito;
    }

    public T getValor() {
        return valor;
    }

    public String getError() {
        return error;
    }
}