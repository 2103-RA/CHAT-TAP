# Guía de instalación y configuración

## Requisitos

- Java JDK 17 o superior
- JavaFX SDK compatible con tu versión de JDK
- XAMPP (incluye MariaDB)
- Git y cuenta de GitHub

## 1. Base de datos

1. Inicia **Apache** y **MySQL/MariaDB** desde el panel de XAMPP.
2. Abre phpMyAdmin y crea la base de datos `chat_db`.
3. Ejecuta el script SQL del proyecto para crear las tablas `usuarios`, `salas`, `sala_usuarios` y `mensajes`.

## 2. Configuración de la conexión

En `ConexionBD` define:

- URL: `jdbc:mariadb://localhost:3306/chat_db`
- Usuario y contraseña de MariaDB (por defecto, `root` sin contraseña en XAMPP)

## 3. Ejecutar el proyecto

1. Clona el repositorio: `git clone <url-del-repo>`
2. Abre la carpeta en tu IDE.
3. Agrega el JavaFX SDK y el conector JDBC de MariaDB al classpath.
4. Ejecuta la clase principal.

## 4. Flujo de trabajo con Git

- Trabaja en una rama por tarea: `git checkout -b feature/nombre-tarea`
- Haz commits pequeños y descriptivos.
- Sube tus cambios y abre un Pull Request para revisión antes de integrarlos a `main`.
- Sincroniza con `git pull` antes de empezar a trabajar.

## Buenas prácticas

- No subas contraseñas ni archivos de configuración local al repositorio.
- Prueba cada cambio antes de integrarlo.
- Documenta las decisiones importantes en `docs/05-decisiones/`.