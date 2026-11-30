# Registro de Decisiones

| #  | Fecha | Decisión | Motivo                                                                                                                 |
|----|---|---|------------------------------------------------------------------------------------------------------------------------|
| 1  | 2026-11-27 | Usar una sola tabla salas para chats individuales y grupales, con la columna es_grupo | Evita manejar dos tipos de conversación en la base de datos                                                            |
| 2  | 2026-11-27 | Usar MariaDB (XAMPP) como motor de base de datos | Es el entorno instalado; es compatible con MySQL                                                                       |
| 3  | 2026-11-27 | Usar SHA-1 para contraseñas | Requisito académico; en un sistema real se recomendaría bcrypt o Argon2                                                |
| 4  | 2026-11-27 | Trabajar con ramas main, develop y feature/... | Permite avanzar por partes y revisar el trabajo de cada integrante                                                     |
| 5  | 2026-11-27 | Usar username como identificador único | Es único y fácil de recordar, como en Instagram o X                                                                    |
| 6  | 2026-11-27 | Calcular el nombre del chat en el código | Un chat individual muestra el nombre del otro usuario; un grupo muestra su nombre                                      |
| 7  | 2026-11-27 | No usar tabla de archivos; guardarlos en mensaje con tipo ARCHIVO | Evita una tabla extra innecesaria                                                                                      |
| 8  | 2026-11-27 | Guardar archivos con nombre aleatorio (UUID) | Evita que dos archivos con el mismo nombre se sobrescriban                                                             |
| 9  | 2026-11-27 | Restringir con CHECK que los grupos tengan nombre | La base garantiza la regla aunque el código falle                                                                      |
| 10 | 2026-11-27 | Agregar índices en mensaje y miembros_sala | Acelera cargar el historial y listar las salas de un usuario                                                           |
| 11 | 2026-11-27 | Usar solo los tipos TEXTO y ARCHIVO | La extensión del archivo ya indica si es imagen o PDF                                                                  |
| 12 | 2026-11-27 | Cifrar con AES y codificar en Base64 | AES produce bytes; Base64 los convierte en texto seguro                                                                |
| 13 | 2026-11-27 | Borrar en cascada los mensajes de un usuario eliminado | Decisión simple para el proyecto                                                                                       |
| 14 | 2026-11-28 | Cifrar mensajes con AES/CBC/PKCS5Padding (IV aleatorio) y codificar en Base64 | Garantiza texto ASCII seguro en una sola línea sin romper el separador  del protocolo de red y preserva UTF-8 y emojis |
| 15 | 2026-11-29 | Abrir una conexión JDBC por operación en lugar de compartir una | Evita que varios hilos del servidor usen la misma conexión al mismo tiempo |
| 16 | 2026-11-29 | Validar que el usuario pertenezca a la sala antes de enviar o leer mensajes | Evita que alguien escriba o lea conversaciones ajenas |
| 17 | 2026-11-29 | Enviar contraseña en Base64 sin hash por socket y calcular SHA-1 en el servidor | Evita que el cliente dependa de la lógica de seguridad; en una red real se usaría TLS |
| 18 | 2026-11-30 | Los archivos se guardan en disco con nombre UUID y se transmiten en Base64 dentro del protocolo | UUID evita colisiones de nombres; Base64 permite enviar binarios en una sola línea de texto |
| 19 | 2026-11-30 | El límite de tamaño de archivos es de 2 MB | Cada archivo viaja completo en una sola línea del protocolo; un límite bajo evita saturar la conexión |
| 20 | 2026-11-30 | Los archivos no se cifran, solo los mensajes de texto | El cifrado AES está diseñado para texto; los archivos ya van codificados en Base64 y no necesitan confidencialidad adicional en este proyecto académico |
| 21 | 2026-11-30 | No implementar el patrón Strategy | Ya se cumplen cuatro patrones (Singleton, DAO, Factory Method y Observer); agregar Strategy no aportaba claridad al proyecto |