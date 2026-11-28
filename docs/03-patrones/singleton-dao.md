Patrones de Diseño: Singleton y DAO

1. Patrón Singleton (`app.dao.Conexion`)
- **Problema:** Abrir múltiples conexiones descontroladas a MariaDB consume recursos innecesarios y dificulta centralizar la configuración de credenciales.
- **Solución:** `Conexion` utiliza un constructor privado y el método sincronizado `getInstancia()` para garantizar una única instancia de gestor de conexión en toda la aplicación, leyendo `db.url`, `db.user` y `db.password` desde `config.properties`.

2. Patrón DAO (`UsuarioDAO`, `SalaDAO`, `MensajeDAO`)
- **Problema:** Mezclar sentencias SQL y `ResultSet` con la lógica de negocio o la interfaz JavaFX genera código difícil de mantener y probar.
- **Solución:** Cada entidad del dominio cuenta con su propia clase DAO dentro de `app.dao` que encapsula el acceso a MariaDB mediante `PreparedStatement` (previniendo inyección SQL) y devuelve objetos del paquete `app.modelo`.