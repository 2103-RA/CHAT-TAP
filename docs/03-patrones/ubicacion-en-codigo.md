# Ubicación de los patrones en el código


| Patrón | Clase | Línea | Qué hace allí |
|---|---|---|---|
| MVC (controlador) | `app/controlador/ChatController.java` | 101 | Se suscribe a la red al entrar a la pantalla |
| MVC (controlador) | `app/controlador/ChatController.java` | 218 | Envía la operación al servidor con `Main.getCliente()` |
| MVC (excepción) | `app/controlador/ChatController.java` | 7 | Importa `GestorArchivos` para leer y guardar archivos locales |
| MVC (modelo) | `app/modelo/Mensaje.java` | 22 | Constructor del modelo de mensaje |
| Singleton | `app/dao/Conexion.java` | 12 | Declaración de la clase |
| Singleton | `app/dao/Conexion.java` | 32 | `getInstancia()`, método sincronizado |
| Conexión por operación | `app/dao/Conexion.java` | 39 | `nuevaConexion()` |
| DAO / Repositorio | `app/dao/Repositorio.java` | 13 | Interfaz `Repositorio<T, ID>` |
| DAO | `app/dao/UsuarioDAO.java` | 15 | Implementa `Repositorio<Usuario, String>` |
| DAO | `app/dao/SalaDAO.java` | 18 | Implementa `Repositorio<Sala, Integer>` |
| DAO | `app/dao/MensajeDAO.java` | 17 | Implementa `Repositorio<Mensaje, Integer>` |
| Observer (sujeto) | `app/red/Cliente.java` | 18 | Lista `CopyOnWriteArrayList` de observadores |
| Observer (sujeto) | `app/red/Cliente.java` | 33 | `iniciarEscucha()`, hilo que recibe líneas |
| Observer (registro) | `app/red/Cliente.java` | 55 | `agregarObservador(...)` |
| Observer (baja) | `app/red/Cliente.java` | 61 | `quitarObservador(...)` |
| Observer (interfaz) | `app/red/ObservadorMensajes.java` | 3 | Define `alRecibir` y `alDesconectar` |
| Observer (suscripción) | `app/controlador/LoginController.java` | 30 | Se suscribe al entrar |
| Observer (baja) | `app/controlador/LoginController.java` | 54 | Se da de baja antes de cambiar de pantalla |
| Observer (suscripción) | `app/controlador/RegistroController.java` | 37 | Se suscribe al entrar |
| Observer (baja) | `app/controlador/RegistroController.java` | 71 | Se da de baja antes de cambiar de pantalla |
| Observer (suscripción) | `app/controlador/ChatController.java` | 101 | Se suscribe al entrar |
| Observer (baja) | `app/controlador/ChatController.java` | 211 | Se da de baja al cerrar sesión |
| Genérico | `app/modelo/Resultado.java` | 9 | Clase `Resultado<T>` |
| Genérico | `app/modelo/Resultado.java` | 28, 39 | Métodos `ok(...)` y `fallo(...)` |
| Genérico | `app/red/PaqueteRed.java` | 3 | Clase `PaqueteRed<T>` |
| Pool de hilos | `app/red/Servidor.java` | 15 | `Executors.newCachedThreadPool()` |
| Mapa concurrente | `app/red/Servidor.java` | 16 | `ConcurrentHashMap` de conectados |
| Hilo por cliente | `app/red/ManejadorCliente.java` | 28 | Implementa `Runnable` |
