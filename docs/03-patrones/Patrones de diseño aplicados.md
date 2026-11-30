# Patrones de diseño aplicados

## Resumen

| Patrón | Clase o clases | Problema que resuelve |
|---|---|---|
| Singleton | `app.dao.Conexion` | Guardar la configuración de la base de datos en un solo punto. |
| DAO | `UsuarioDAO`, `SalaDAO`, `MensajeDAO` | Separar el SQL del resto del programa. |
| Factory Method | `app.modelo.MensajeFactory` | Crear mensajes de tipo TEXTO o ARCHIVO desde un solo lugar. |
| Observer | `app.red.ObservadorMensajes`, `app.red.Cliente` y los controladores de JavaFX | Actualizar la pantalla cuando llega un dato desde el servidor. |

Se aplican cuatro patrones, que es el mínimo que pide el proyecto. Se consideró también Strategy para validar datos, pero se descartó porque las validaciones ya están claras en los servicios y agregar una interfaz solo complicaba el código.

## Singleton

`Conexion` tiene un constructor privado y un método `getInstancia()`, que devuelve siempre el mismo objeto. Ese objeto guarda la configuración (`db.url`, `db.user` y `db.password`) leída de `config.properties`.

El Singleton no comparte una conexión. Cada operación de los DAO pide una conexión nueva con `nuevaConexion()` y la cierra al terminar. Así, varios hilos del servidor no usan la misma conexión al mismo tiempo.

## DAO

Cada entidad tiene su propia clase DAO dentro de `app.dao`:
- `UsuarioDAO` para `usuario`.
- `SalaDAO` para `sala` y `miembros_sala`.
- `MensajeDAO` para `mensaje`.

Todas las consultas usan `PreparedStatement`, lo que evita inyección SQL. Los DAO devuelven objetos de `app.modelo`, así que el resto del programa no trabaja con `ResultSet`.

## Factory Method

`MensajeFactory.crear(tipo, idSala, remitente, contenido)` recibe el tipo de mensaje y devuelve un objeto `Mensaje` listo para guardarse. Para `TEXTO`, el contenido se cifra antes de guardarse. Para `ARCHIVO`, el contenido es el nombre original y el nombre guardado en el servidor, separados por `|`.

Quien llama a la fábrica no decide cómo se arma cada tipo de mensaje.

## Observer

- `ObservadorMensajes` es la interfaz con dos métodos: `alRecibir(PaqueteRed<String>)` y `alDesconectar()`.
- `Cliente` es quien emite los eventos. Guarda la lista de observadores y avisa a cada uno cuando llega una línea del servidor o cuando se pierde la conexión.
- `LoginController`, `RegistroController` y `ChatController` implementan la interfaz. Se suscriben al entrar a su pantalla y se dan de baja con `quitarObservador` antes de cambiar de escena. Así una pantalla no reacciona a respuestas que no le corresponden.