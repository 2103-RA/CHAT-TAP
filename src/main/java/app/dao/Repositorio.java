package app.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico base para los DAOs del sistema.
 *
 * @param <T>  tipo de entidad del modelo (Usuario, Sala, Mensaje)
 * @param <ID> tipo de la llave primaria (String, Integer)
 */
public interface Repositorio<T, ID> {

    T guardar(T entidad) throws SQLException;

    Optional<T> buscarPorId(ID id) throws SQLException;

    List<T> listarTodos() throws SQLException;

    boolean eliminar(ID id) throws SQLException;
}