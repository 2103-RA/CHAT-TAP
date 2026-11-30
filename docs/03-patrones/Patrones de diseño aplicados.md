# Patrones de diseño aplicados

Este documento describe los cuatro patrones que existen en el código de la rama `feature/archivos`. La ubicación de cada uno está en [ubicacion-en-codigo.md](ubicacion-en-codigo.md).

## Resumen

| Patrón | Dónde se aplica | Qué resuelve |
|---|---|---|
| MVC | Interfaz gráfica (`vista`, `controlador`) y modelo de datos | Separa lo que se ve, lo que responde a las acciones y los datos. |
| Singleton | `app.dao.Conexion` | Guarda una sola configuración de conexión a la base de datos. |
| DAO | `UsuarioDAO`, `SalaDAO`, `MensajeDAO` | Separa el SQL del resto del programa. |
| Observer | `app.red.Cliente` con `ObservadorMensajes` | Avisa a las pantallas cuando llega un mensaje de red. |

## MVC

El proyecto separa tres partes:

- **Modelo**: las clases de datos (`Usuario`, `Sala`, `Mensaje`, `TipoMensaje`) y las reglas de negocio de los servicios (`AutenticacionService`, `ChatService`, `GestorArchivos`), que consultan a la base mediante los DAO.
- **Vista**: los archivos FXML de `src/main/resources/vista` (`login.fxml`, `registro.fxml`, `chat.fxml`). Solo describen la pantalla.
- **Controlador**: las clases de `app.controlador`. Reciben las acciones del usuario, envían la operación al servidor por medio de `Main.getCliente()` y actualizan la vista cuando llega la respuesta.

Las pantallas no acceden a la base de datos. Ninguno de los controladores importa un DAO. Hay una excepción pequeña: `ChatController` importa `GestorArchivos` para leer y escribir archivos en la computadora del usuario al adjuntar o descargar. Es una decisión práctica y se puede documentar como tal.

## Singleton

`Conexion` tiene un constructor privado y el método `getInstancia()`, que es `synchronized`. Así, todos los DAO piden la configuración por el mismo punto.

Lo que el singleton guarda es la configuración (URL, usuario y contraseña). No guarda una conexión abierta. Cada operación llama a `nuevaConexion()` y cierra su conexión al terminar con `try-with-resources` (decisión 15). Esto evita que varios hilos del servidor compartan una misma conexión JDBC.

## DAO

Cada entidad tiene su DAO: `UsuarioDAO`, `SalaDAO` y `MensajeDAO`. Todo el SQL está en esas clases. El resto del sistema trabaja con objetos `Usuario`, `Sala` y `Mensaje`.

Los tres implementan la interfaz genérica `Repositorio<T, ID>`, que define las operaciones básicas. El parámetro `ID` cambia según la entidad: `String` para usuarios (el `username`) e `Integer` para salas y mensajes.

## Observer

Este patrón une la red con las pantallas.

- `Cliente` guarda la lista de observadores en un `CopyOnWriteArrayList`, que permite agregar o quitar observadores mientras el hilo de escucha los recorre.
- Cuando llega una línea del servidor, `Cliente` avisa a cada observador con `alRecibir(PaqueteRed)`.
- Los observadores son `LoginController`, `RegistroController` y `ChatController`. Cada uno se suscribe al entrar a su pantalla.
- Cada controlador se da de baja antes de cambiar de escena. Si no lo hiciera, la pantalla anterior seguiría recibiendo mensajes. Este problema apareció en el login y se corrigió en el commit `4a61940`.
- Como la red llama desde otro hilo, cada controlador actualiza la interfaz dentro de `Platform.runLater(...)`.
