# Análisis del sistema

## Descripción del problema

En muchos entornos de trabajo y estudio, las personas se comunican por varios canales a la vez: mensajes sueltos, correos y archivos enviados sin contexto. Como resultado, la conversación se fragmenta, el historial se pierde y no siempre es claro quién recibió qué información.

Un chat centralizado resuelve parte de ese problema, siempre que conserve el historial, separe las conversaciones individuales de las grupales y permita compartir archivos dentro de la misma conversación. Esta aplicación busca cubrir esas necesidades mediante un servidor que concentra los mensajes y una interfaz de escritorio que los muestra al usuario.

## Objetivo general

Desarrollar una aplicación de chat multiusuario de escritorio, con arquitectura cliente-servidor, que permita a los usuarios registrarse, iniciar sesión y comunicarse mediante mensajes de texto y archivos, tanto en conversaciones individuales como grupales, con la información guardada en una base de datos relacional.

## Objetivos específicos

1. Implementar un servidor capaz de atender varias conexiones al mismo tiempo y de difundir cada mensaje solamente a los miembros de la conversación correspondiente.
2. Diseñar una base de datos relacional que guarde usuarios, salas, membresías y mensajes, y que cifre el contenido de los mensajes de texto antes de almacenarlo.
3. Construir la interfaz gráfica con JavaFX, organizada según el patrón MVC, y aplicar al menos cuatro patrones de diseño que estén justificados en el código.
4. Autenticar a los usuarios con contraseñas protegidas mediante SHA-1 y verificar que cada persona solo pueda leer y enviar mensajes en las conversaciones de las que es miembro.

## Justificación

El proyecto responde a una necesidad concreta: contar con un medio de comunicación interno que conserve el historial y que no dependa de servicios externos. Además, el desarrollo de la aplicación permite trabajar en los temas centrales de la materia: programación orientada a objetos, comunicación por sockets, programación concurrente, acceso a bases de datos mediante JDBC, diseño por capas y control de versiones con Git.

Construir el sistema completo, desde el protocolo de red hasta la interfaz, permite comprender cómo se relacionan esas piezas. Este conocimiento es difícil de obtener solo a partir de ejemplos aislados.

## Diagrama de casos de uso

El diagrama se encuentra en el archivo `diagrama-casos-uso.png`. Muestra al usuario como único actor y los casos de uso descritos en la tabla de la sección de casos de uso del sistema.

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
- **RNF03.** La información se guarda en MySQL (MariaDB).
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

No incluye: cifrado de archivos, videollamadas ni notificaciones fuera de la aplicación.