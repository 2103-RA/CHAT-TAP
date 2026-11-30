Patrones de Diseño: Singleton y DAO

1. Patrón Singleton (`app.dao.Conexion`)
- **Problema:** Centralizar la lectura de credenciales de MariaDB en un solo punto evita duplicar la carga de configuración en cada clase DAO, mientras que en un servidor multihilo cada operación debe usar su propia conexión independiente.
- **Solución:** `Conexion` utiliza un constructor privado y el método sincronizado `getInstancia()` para garantizar una única instancia que guarda la configuración (`db.url`, `db.user` y `db.password` desde `config.properties`), y expone `nuevaConexion()` para que cada operación abra y cierre su propia conexión.

2. Patrón DAO (`UsuarioDAO`, `SalaDAO`, `MensajeDAO`)
- **Problema:** Mezclar sentencias SQL y `ResultSet` con la lógica de negocio o la interfaz JavaFX genera código difícil de mantener y probar.
- **Solución:** Cada entidad del dominio cuenta con su propia clase DAO dentro de `app.dao` que encapsula el acceso a MariaDB mediante `PreparedStatement` (previniendo inyección SQL) y devuelve objetos del paquete `app.modelo`.