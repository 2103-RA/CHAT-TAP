# Análisis del sistema

## Propósito

Aplicación de chat multiusuario de escritorio. Los usuarios inician sesión, crean o se unen a salas y se comunican mediante mensajes de texto o archivos.

## Requerimientos funcionales

| ID | Requerimiento |
|----|---------------|
| RF01 | El usuario se registra con nombre de usuario y contraseña. |
| RF02 | El usuario inicia sesión; la contraseña se verifica con hash SHA-1. |
| RF03 | El usuario crea chats uno a uno o grupales. |
| RF04 | Un chat uno a uno y uno grupal se guardan en la misma tabla de salas; una columna indica si es grupo. |
| RF05 | El usuario envía mensajes de texto. |
| RF06 | El usuario envía archivos como mensaje. |
| RF07 | La lista de mensajes se actualiza sola cuando llega un mensaje nuevo. |
| RF08 | El usuario consulta el historial de mensajes de una sala. |

## Requerimientos no funcionales

- **RNF01.** La interfaz se construye con JavaFX.
- **RNF02.** La arquitectura sigue el patrón MVC.
- **RNF03.** La información se guarda en MariaDB (XAMPP).
- **RNF04.** El código se versiona con Git y GitHub.
- **RNF05.** El proyecto aplica al menos 4 patrones de diseño.

## Casos de uso principales

| Caso de uso | Actor | Descripción breve |
|-------------|-------|-------------------|
| Iniciar sesión | Usuario | Ingresa credenciales y accede al chat. |
| Crear sala | Usuario | Define tipo (uno a uno o grupo) e integrantes. |
| Enviar mensaje | Usuario | Escribe texto o adjunta un archivo en una sala. |
| Recibir mensaje | Usuario | La vista muestra el mensaje nuevo sin recargar. |

## Alcance

Incluye: chat en tiempo real entre usuarios conectados, persistencia en base de datos y envío de archivos.

No incluye: cifrado de mensajes, videollamadas ni notificaciones fuera de la aplicación.