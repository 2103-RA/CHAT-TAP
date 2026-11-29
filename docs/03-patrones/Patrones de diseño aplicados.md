# Patrones de diseño aplicados

## Resumen

| Patrón | Dónde se usa | Por qué |
|--------|--------------|---------|
| MVC | Estructura general de la aplicación | Separa la interfaz, los datos y la lógica de control. |
| Singleton | `ConexionBD` | Solo debe existir una conexión compartida a la BD. |
| DAO | `UsuarioDAO`, `SalaDAO`, `MensajeDAO` | Separa el SQL del resto del programa. |
| Observer | Modelo → Vista | La pantalla se actualiza sola cuando llega un mensaje. |
| Factory Method | Creación de mensajes | Crear mensajes de tipo texto o archivo sin usar `if` por todos lados. |
| Strategy | Validación de datos | Cambiar la regla de validación sin modificar el código que la usa. |

## MVC

El modelo guarda los datos, la vista muestra la interfaz y el controlador responde a las acciones del usuario. Ninguna vista accede directamente a la base de datos.

## Singleton

`ConexionBD` mantiene una única instancia con la conexión a MariaDB. Todos los DAO obtienen la conexión a través de ella.

## DAO

Cada entidad tiene su DAO. Las consultas SQL quedan dentro de estas clases; el resto del sistema trabaja con objetos `Usuario`, `Sala` y `Mensaje`.

## Observer

El modelo mantiene una lista de observadores (vistas). Al recibir un mensaje nuevo, notifica a cada observador, que actualiza la pantalla.

## Factory Method

`MensajeFactory` recibe el tipo solicitado y devuelve `MensajeTexto` o `MensajeArchivo`. El controlador no decide qué clase crear.

## Strategy

La validación se define con una interfaz `EstrategiaValidacion`. Las implementaciones concretas (por ejemplo, longitud mínima de contraseña o tamaño máximo de archivo) se intercambian sin cambiar el controlador.