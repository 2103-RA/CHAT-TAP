# Guía técnica de CHAT TAP

Esta guía describe cómo está construido el sistema: capas, protocolo, flujos principales, configuración, pruebas y limitaciones. Las clases citadas corresponden a la rama `feature/archivos`.

## 1. Arquitectura

El sistema tiene dos programas que se ejecutan por separado: el **servidor** y el **cliente**.

```
Cliente JavaFX                              Servidor (puerto 5000)
---------------                             ----------------------
Controladores (login, registro, chat)       ManejadorCliente (un hilo por cliente)
        |                                           |
   Cliente (socket + hilo de escucha)  <--->  Protocolo (líneas de texto)
                                                    |
                                            Servicios (AutenticacionService,
                                            ChatService, GestorArchivos)
                                                    |
                                            DAO (UsuarioDAO, SalaDAO, MensajeDAO)
                                                    |
                                            MariaDB (chat_db)
```

Paquetes principales:

| Paquete | Contenido |
|---|---|
| `app` | `Main`, punto de entrada de la aplicación cliente. |
| `app.controlador` | `LoginController`, `RegistroController`, `ChatController`. |
| `app.modelo` | `Usuario`, `Sala`, `Mensaje`, `TipoMensaje`, `Resultado<T>`. |
| `app.dao` | `Conexion`, `Repositorio<T, ID>`, `UsuarioDAO`, `SalaDAO`, `MensajeDAO`. |
| `app.servicio` | `AutenticacionService`, `ChatService`, `Cifrado`, `GestorArchivos`. |
| `app.red` | `Servidor`, `ManejadorCliente`, `Cliente`, `ObservadorMensajes`, `Protocolo`, `PaqueteRed<T>`. |

## 2. Protocolo de red

Cada mensaje es una línea de texto terminada en salto de línea:

```
OPERACION|datos
```

El separador es `|`. La división se hace con un límite de dos partes, así que el resto de la línea puede contener `|` sin romperse. Los textos libres (mensajes, nombres de grupo, contenido de archivos) van codificados en Base64 para que no rompan la línea.

| Operación | Dirección | Datos | Uso |
|---|---|---|---|
| `LOGIN` | Cliente → Servidor | usuario, contraseña | Iniciar sesión. |
| `REGISTRO` | Cliente → Servidor | usuario, nombre, contraseña | Crear cuenta. |
| `RESPUESTA` | Servidor → Cliente | resultado | Respuesta a una operación. |
| `ERROR` | Servidor → Cliente | motivo | Error en una operación. |
| `PRUEBA` | Cliente → Servidor | texto | Verificar la conexión. |
| `USUARIOS` | Cliente → Servidor | — | Listar usuarios. |
| `CONTACTOS` | Cliente → Servidor | — | Listar salas del usuario con no leídos. |
| `CHAT_DIRECTO` | Cliente → Servidor | usuario | Abrir o crear un chat directo. |
| `CREAR_GRUPO` | Cliente → Servidor | nombre, miembros | Crear un grupo. |
| `NUEVO_GRUPO` | Servidor → Cliente | sala | Aviso de un grupo nuevo. |
| `HISTORIAL` | Cliente → Servidor | id de sala | Historial de la sala. |
| `MARCAR_LEIDO` | Cliente → Servidor | id de sala | Pone los no leídos en cero. |
| `MSG` | Cliente → Servidor | id de sala, texto | Enviar un mensaje de texto. |
| `NUEVO_MENSAJE` | Servidor → Cliente | sala, autor, texto | Aviso de un mensaje nuevo. |
| `SUBIR_ARCHIVO` | Cliente → Servidor | id de sala, nombre, bytes en Base64 | Enviar un archivo (máximo 2 MB). |
| `DESCARGAR` | Cliente → Servidor | id de mensaje | Pedir un archivo. |
| `NUEVO_ARCHIVO` | Servidor → Cliente | sala, autor, nombre | Aviso de un archivo nuevo. |

Formato del historial (Fase 10): cada elemento viaja como `autor,fecha,base64(contenido)`. El diseño original también incluía id y tipo del mensaje. Este punto está pendiente de acordar entre los integrantes del equipo.

## 3. Flujos principales

### Inicio de sesión

1. `LoginController` envía `LOGIN` en un hilo nuevo, para no congelar la interfaz.
2. `ManejadorCliente` pasa los datos a `AutenticacionService.iniciarSesion`.
3. El servicio calcula el SHA-1 de la contraseña y lo compara con `UsuarioDAO`.
4. El servidor responde con `RESPUESTA` o `ERROR`. La pantalla se actualiza con `Platform.runLater`.

### Chat directo y mensajes

1. `CHAT_DIRECTO` llama a `ChatService.obtenerOCrearChatDirecto`. Si ya existe una sala entre los dos usuarios, la devuelve.
2. `MSG` llama a `ChatService.enviarMensaje`. El servicio verifica que el remitente pertenezca a la sala (`SalaDAO.esMiembro`), cifra el texto con AES y lo guarda.
3. `ManejadorCliente.notificarMiembros` envía `NUEVO_MENSAJE` a los miembros conectados.
4. El receptor recibe la línea en `Cliente`, que avisa a sus observadores.

### Archivos

1. `ChatController` revisa que el archivo pese 2 MB o menos.
2. `SUBIR_ARCHIVO` llega a `ManejadorCliente`, que guarda los bytes con `GestorArchivos.guardar`. El archivo se renombra con un UUID y conserva su extensión.
3. `ChatService.registrarArchivo` crea un `Mensaje` de tipo `ARCHIVO`, con el contenido `nombreOriginal|nombreGuardado`.
4. `DESCARGAR` verifica que el solicitante sea miembro de la sala y devuelve el archivo en Base64.

### Cierre de sesión

`ChatController` se da de baja como observador (línea 211). El servidor quita al usuario de `conectados` cuando se cierra el socket.

## 4. Seguridad

| Elemento | Implementación | Clase |
|---|---|---|
| Contraseñas | SHA-1 (requisito académico) | `Cifrado.hashSha1` |
| Mensajes de texto | AES/CBC/PKCS5Padding con IV aleatorio de 16 bytes. El IV va al inicio del mensaje y todo se codifica en Base64. | `Cifrado.cifrarAes`, `descifrarAes` |
| Archivos | Sin cifrado. Solo se codifican en Base64 para viajar en la línea. | `GestorArchivos` |
| Nombres de archivo | UUID, para evitar colisiones. Se rechazan separadores de ruta y `..`. | `GestorArchivos.leer` |
| Pertenencia a la sala | Antes de enviar o leer mensajes se verifica que el usuario sea miembro. | `SalaDAO.esMiembro` |

La clave AES se lee de `config.properties` (propiedad `aes.key`, de 16, 24 o 32 caracteres). Ese archivo no se sube al repositorio (aparece en `.gitignore`).

## 5. Patrones y genéricos

La ubicación de cada patrón, con líneas, está en [ubicacion-en-codigo.md](../03-patrones/ubicacion-en-codigo.md). En resumen:

- **MVC**: separa vista, controlador y modelo.
- **Singleton**: `Conexion` (solo guarda la configuración).
- **DAO** con **Repositorio genérico**: `UsuarioDAO`, `SalaDAO`, `MensajeDAO`.
- **Observer**: `Cliente` avisa a `LoginController`, `RegistroController` y `ChatController`.
- **Genéricos**: `Resultado<T>`, `PaqueteRed<T>`, `Repositorio<T, ID>`.
- **MVC**: vistas en `vista` (FXML), controladores en `app.controlador` y modelo en `app.modelo`, con los servicios y los DAO como capa de datos.

## 6. Configuración

Crear `config.properties` en la raíz del proyecto (con el nombre exacto, sin `.txt`):

```properties
db.url=jdbc:mysql://localhost:3306/chat_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
db.user=root
db.password=
aes.key=TAP2026clave1234
```

Al ejecutar desde IntelliJ, el directorio de trabajo de la configuración de ejecución debe ser la raíz del proyecto. Si no lo es, aparece el error "No se encontró config.properties".

## 7. Pruebas

Las pruebas están en `src/test/java` y usan JUnit 5:

| Archivo | Qué prueba |
|---|---|
| `app/modelo/ModeloTest.java` | Modelo y `Resultado<T>`. |
| `app/dao/DaoTest.java` | DAO y conexión a la base. |
| `app/servicio/CifradoTest.java` | Hash y cifrado AES. |
| `app/servicio/ServiciosTest.java` | `AutenticacionService` y `ChatService`. |
| `app/servicio/GestorArchivosTest.java` | Guardado, lectura y límites de archivos. |
| `app/red/PaqueteRedTest.java` | `PaqueteRed<T>`. |
| `app/red/ProtocoloTest.java` | Formato de línea y Base64. |
| `app/red/LoginTest.java` | Login y registro por la red. |
| `app/red/RedTest.java` | Conexión de dos clientes. |
| `app/red/ArchivosTest.java` | Envío y descarga de archivos. |

Las pruebas de registro de resultados (evidencias de ejecución) se hacen en un documento aparte.

## 8. Limitaciones conocidas

- SHA-1 no es seguro para contraseñas reales. Se usa por requisito del curso; un sistema real debería usar bcrypt o Argon2.
- El tráfico no va cifrado por la red. Los datos viajan en claro (salvo los mensajes de texto, cifrados en la base de datos). En una red real se usaría TLS.
- Los archivos viajan completos dentro de una línea, por eso el límite es de 2 MB.
- La clave AES está en un archivo local, no en un gestor de secretos.
- Al cerrar sesión, el servidor solo quita al usuario cuando se cierra el socket.
