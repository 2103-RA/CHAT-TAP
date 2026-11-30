Uso de Programación Genérica: `Repositorio<T, ID>`

- **Ubicación:** `src/main/java/app/dao/Repositorio.java`
- **Propósito:** Define el contrato CRUD estándar (`guardar`, `buscarPorId`, `listarTodos`, `eliminar`) parametrizado por tipo de entidad `<T>` y tipo de llave primaria `<ID>`.
- **Aplicación:**
    - `UsuarioDAO implements Repositorio<Usuario, String>` (llave primaria `username`).
    - `SalaDAO implements Repositorio<Sala, Integer>` (llave primaria `id_sala`).
    - `MensajeDAO implements Repositorio<Mensaje, Integer>` (llave primaria `id_mensaje`).