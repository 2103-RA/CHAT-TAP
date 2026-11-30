# Diseño del sistema

## Arquitectura MVC

| Capa | Responsabilidad | Componentes |
|------|-----------------|-------------|
| Modelo | Datos y reglas del negocio | `Usuario`, `Sala`, `Mensaje`, DAOs |
| Vista | Interfaz gráfica (JavaFX) | Pantallas de login, lista de salas y chat |
| Controlador | Recibe eventos de la vista y actualiza el modelo | `LoginController`, `ChatController` |

Flujo: la vista envía una acción al controlador → el controlador llama al modelo → el modelo notifica a la vista.

## Diagrama de clases (resumen)

```
Usuario 1 ---- * Mensaje * ---- 1 Sala
Sala * ---- * Usuario   (tabla de integrantes)
Mensaje
  - tipo: TEXTO | ARCHIVO
```

# Diseño del sistema

## Arquitectura

El proyecto sigue el patrón Modelo-Vista-Controlador (MVC) y se divide en paquetes:

| Paquete | Responsabilidad |
|---|---|
| `app.modelo` | Clases de datos: `Usuario`, `Sala`, `Mensaje`, `TipoMensaje`, `Resultado<T>` y `MensajeFactory`. |
| `app.dao` | Acceso a la base de datos: `Conexion`, `Repositorio<T, ID>`, `UsuarioDAO`, `SalaDAO` y `MensajeDAO`. |
| `app.servicio` | Reglas del negocio: `AutenticacionService`, `ChatService`, `Cifrado` y `GestorArchivos`. |
| `app.red` | Comunicación por sockets: `Servidor`, `ManejadorCliente`, `Cliente`, `PaqueteRed<T>`, `Protocolo` y `ObservadorMensajes`. |
| `app.controlador` | Controladores de JavaFX: `LoginController`, `RegistroController` y `ChatController`. |
| `resources/vista` | Pantallas en FXML: `login.fxml`, `registro.fxml` y `chat.fxml`. |

La vista nunca toca la base de datos. Los controladores piden acciones al `Cliente`, y el `Servidor` las resuelve con los servicios.

## Modelo de datos

**usuario**
- `username` (PK): identificador único, como en Instagram o X.
- `nombre_usuario`: nombre visible en la pantalla.
- `password_sha1`: hash SHA-1 de la contraseña.
- `fecha_registro`

**sala**
- `id_sala` (PK)
- `nombre_sala`: nulo en chats individuales; obligatorio en grupos.
- `es_grupo`: indica si es grupo o chat individual.
- `creada_por` (FK a `usuario`)
- `fecha_creacion`

**miembros_sala**
- `sala_id` y `usuario_username` (llave compuesta)

**mensaje**
- `id_mensaje` (PK)
- `sala_id` (FK a `sala`)
- `remitente_username` (FK a `usuario`)
- `contenido`: texto cifrado en Base64 o, para archivos, `nombreOriginal|nombreGuardado`.
- `tipo`: `TEXTO` o `ARCHIVO`.
- `fecha_envio`

La restricción `chk_nombre_sala` garantiza que un grupo tenga nombre y que un chat individual no lo tenga.

## Protocolo

Cada línea tiene la forma `OPERACION|datos`. Los textos libres viajan codificados en Base64 para que el separador `|` nunca aparezca dentro del contenido.

| Operación | Dirección | Datos |
|---|---|---|
| `LOGIN` | Cliente → servidor | `usuario\|contraseñaCodificada` |
| `REGISTRO` | Cliente → servidor | `usuario\|nombre\|contraseñaCodificada` |
| `USUARIOS` | Cliente → servidor | Vacío |
| `CONTACTOS` | Cliente → servidor | Vacío |
| `CHAT_DIRECTO` | Cliente → servidor | `usernameCodificado` |
| `CREAR_GRUPO` | Cliente → servidor | Nombre y miembros |
| `HISTORIAL` | Cliente → servidor | `idSala` |
| `MARCAR_LEIDO` | Cliente → servidor | `idSala` |
| `MSG` | Cliente → servidor | `idSala\|textoCodificado` |
| `SUBIR_ARCHIVO` | Cliente → servidor | `idSala\|nombreCodificado\|base64Bytes` |
| `DESCARGAR` | Cliente → servidor | `idMensaje` |
| `RESPUESTA` | Servidor → cliente | Texto codificado |
| `ERROR` | Servidor → cliente | Mensaje codificado |
| `NUEVO_MENSAJE` | Servidor → cliente | `idSala\|remitente\|textoCodificado` |
| `NUEVO_ARCHIVO` | Servidor → cliente | `idSala\|remitente\|idMensaje\|nombreCodificado` |
| `NUEVO_GRUPO` | Servidor → cliente | `idSala\|nombreCodificado` |

## Flujo de un mensaje

1. El usuario escribe en `ChatController` y pulsa Enviar.
2. El controlador envía `MSG` con el texto codificado.
3. `ManejadorCliente` lo pasa a `ChatService.enviarMensaje`, que verifica la membresía, cifra el texto y lo guarda con `MensajeDAO`.
4. El servidor reenvía `NUEVO_MENSAJE` a los miembros conectados con `Servidor.enviarA`.
5. Cada cliente recibe la línea en `Cliente`, que avisa a sus observadores, y el controlador actualiza la conversación con `Platform.runLater`.

## Flujo de un archivo

1. El usuario elige el archivo con `FileChooser`. Si pesa más de 2 MB, se rechaza.
2. `ChatController` codifica los bytes en Base64 y envía `SUBIR_ARCHIVO`.
3. `ManejadorCliente` valida el tamaño, guarda el archivo con `GestorArchivos` en `archivos_recibidos/` con un nombre UUID y registra el mensaje de tipo `ARCHIVO`.
4. Los miembros conectados reciben `NUEVO_ARCHIVO`.
5. Para descargar, el cliente envía `DESCARGAR` con el id del mensaje, y el servidor responde con el nombre original y los bytes codificados. El usuario elige dónde guardarlo.

## Diagramas pendientes

- Diagrama de clases.
- Diagrama de secuencia de "enviar mensaje directo".
- Diagrama de base de datos (`chat_db`).
- Bocetos de las pantallas: login, registro, chat y nuevo grupo.