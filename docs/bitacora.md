# Bitácora de avance

Proyecto: **CHAT TAP**, chat cliente-servidor en Java 17, JavaFX y MariaDB.
Integrantes: Raúl Alejandro Anaya Martínez (`2103-RA`) y Emiliano Sauz García (`SauzEG`).

Esta bitácora se armó a partir del historial de Git (`git log`). Cada entrada indica la fecha, quién hizo el cambio y el commit o la Pull Request.

## Semana  (25 al 30 de noviembre de 2026)



| Autor | Actividad | Referencia |
|---|---|---|
| Rauw | Creación del proyecto Maven con JavaFX y de la estructura de carpetas. | `19794aa` |
| Rauw | Script inicial de la base de datos `chat_db`. | `8149b15`, `62cf1e5` |
| Rauw | Actualización del README, del registro de decisiones y de una verificación en la base de datos. | `e2289e1` |



| Autor    | Actividad | Referencia |
|----------|---|---|
| Sauz     | Clases del modelo (`Usuario`, `Sala`, `Mensaje`, `TipoMensaje`), pruebas JUnit y documentación de `Resultado<T>`. Se integró a `develop` mediante la PR #1. | `7e9dbd8`, PR #1 |
| Sauz | Conexión Singleton, interfaz `Repositorio<T, ID>`, DAO y pruebas. Integrado mediante las PR #2 y #3. | `6140e58`, `33c030e`, PR #2, PR #3 |
| Sauz | Integración de la rama de seguridad (cifrado y hash de contraseñas). | PR #4 |
| Sauz | Capa de servicios (`AutenticacionService` y `ChatService`) con pruebas. Integrado mediante la PR #5. | `545f57f`, PR #5 |
| Rauw     | Documentación inicial: análisis, diseño, patrones y guías (versión 1.0). | `3958c48` |



| Autor | Actividad | Referencia |
|---|---|---|
| Rauw | Integración de la documentación a `develop`, con corrección de conflictos. | PR #6, `5296bb2` |
| Rauw | Se abre una conexión JDBC por operación en lugar de compartir una entre hilos. | `23e0d99` |
| Rauw | Verificación de que el usuario pertenezca a la sala antes de enviar o leer mensajes. | `f3f7028` |
| Rauw | Clase `PaqueteRed<T>` con pruebas. | `89f5eb4` |
| Rauw | Protocolo de líneas `OPERACION\|datos` con codificación Base64 y pruebas. | `34d7ca3` |
| Rauw | Servidor y `ManejadorCliente` con una operación de prueba. | `5a96cfb` |
| Rauw | Cliente, `ObservadorMensajes` y prueba con dos clientes conectados. | `6005b54` |
| Rauw | Manejo de `LOGIN` y `REGISTRO` en el servidor, con pruebas. | `b13516c`, `4a26d1f` |
| Rauw | Ventanas de login, registro y esqueleto de chat. | `cdd9388` |
| Rauw | Conexión de la interfaz con el servidor para iniciar sesión. Se agregó el `main` del servidor. | `2af6de7`, `e19c9dc` |
| Rauw | Corrección de observadores al cambiar de pantalla (el botón de login se quedaba gris). | `4a61940` |
| Rauw | Integración de la rama `feature/red` a `develop`. | PR #8 |
| Rauw | Avance inicial de la Fase 8 (chat directo) y corrección de la ventana del chat. | `f97aedc`, `ee988d0` |



| Autor | Actividad | Referencia |
|---|---|---|
| Sauz | Integración del chat directo a `develop`. | PR #9 |
| Sauz | Fase 9: chat grupal, creación de grupos y difusión en la red. | `640508a`, PR #10 |
| Sauz | Fase 10: historial ordenado y contador de mensajes no leídos. | `0e0d5e0`, PR #11, PR #12 |
| Rauw | Fase 11: envío y descarga de archivos (`GestorArchivos`, `SUBIR_ARCHIVO`, `DESCARGAR`, `NUEVO_ARCHIVO`). Está en `feature/archivos`, pendiente de Pull Request. | `aabc0fd` |
| Rauw | Documentación de Etapa 2, 3 y 4 (diagramas, bitácora, patrones, guías). | Esta carpeta |

## Resumen por integrante

| Integrante | Fases y partes principales |
|---|---|
| Rauw | Base del proyecto, script de base de datos, servidor y protocolo de red, interfaz de login y registro, Fase 8 (inicio del chat) y Fase 11 (archivos), documentación. |
| Sauz | Modelo, Singleton y DAO, capa de servicios, chat grupal (Fase 9) e historial con no leídos (Fase 10). |


