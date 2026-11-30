# Guía de instalación y configuración

## Requisitos

- Java JDK 17 o superior.
- Maven.
- IntelliJ IDEA (recomendado).
- XAMPP, con MySQL/MariaDB encendido.

## 1. Base de datos

1. Abre el panel de XAMPP y pulsa **Start** en MySQL.
2. Entra a phpMyAdmin (`http://localhost/phpmyadmin`) y ve a la pestaña **SQL**.
3. Copia el contenido de `db/chat_db.sql`, pégalo y pulsa **Continuar**.

El script borra la base `chat_db` si ya existe, así que cualquier dato anterior se pierde. Al terminar debes ver cuatro tablas: `usuario`, `sala`, `miembros_sala` y `mensaje`.

## 2. Archivo de configuración

Crea el archivo `config.properties` en la carpeta raíz del proyecto, al lado de `pom.xml`. Puedes copiar el contenido de `config.example.properties` y cambiar lo siguiente:

```properties
db.url=jdbc:mysql://localhost:3306/chat_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
db.user=root
db.password=
aes.key=TAP2026clave1234
```

- `db.password` se deja vacío si `root` no tiene contraseña en XAMPP, que es lo normal.
- `aes.key` debe tener exactamente 16 caracteres. Todos los integrantes del equipo deben usar la misma clave; si no coincide, los mensajes no se descifran entre ustedes.

Este archivo está en `.gitignore`, así que no se sube al repositorio. Cada integrante debe crear el suyo.

Revisa que el nombre sea exactamente `config.properties`. En Windows es común que se guarde como `config.properties.txt`. Puedes comprobarlo con `dir config*` en PowerShell.

## 3. Ejecutar el proyecto

1. Abre la carpeta `CHAT-TAP` en IntelliJ.
2. Espera a que Maven descargue las dependencias.
3. Ejecuta primero la clase `app.red.Servidor`. Debe quedar esperando conexiones en el puerto 5000.
4. Ejecuta después `app.Main`, o usa `mvn javafx:run`. Puedes abrir varias ventanas para probar con varios usuarios.

## 4. Uso básico

- **Registro:** crea una cuenta con usuario, nombre, contraseña y confirmación.
- **Inicio de sesión:** entra con tu usuario y contraseña.
- **Nuevo chat:** elige a otro usuario de la lista para abrir una conversación directa.
- **Nuevo grupo:** elige un nombre y los integrantes.
- **Archivos:** adjunta un archivo de hasta 2 MB. El destinatario puede descargarlo y elegir dónde guardarlo.

Los archivos recibidos se guardan en la carpeta `archivos_recibidos/`, que se crea sola en la carpeta del proyecto.

## 5. Problemas comunes

| Síntoma | Causa probable |
|---|---|
| El servidor dice que no encuentra `config.properties` | El archivo tiene otro nombre o está en otra carpeta. |
| El botón se queda deshabilitado y no pasa nada | El servidor no está encendido o falló al leer la configuración. |
| Los mensajes aparecen ilegibles entre dos computadoras | La `aes.key` no es igual en ambas. |
| "Puerto 5000 en uso" | Ya hay otro servidor corriendo. Ciérralo antes de iniciar uno nuevo. |

## 6. Flujo de trabajo con Git

- Trabaja en una rama por tarea: `git checkout -b feature/nombre-tarea`.
- Haz commits pequeños y con mensajes descriptivos.
- Sube la rama y abre un Pull Request hacia `develop`.
- Antes de empezar, sincroniza con `git pull origin develop`.
- No subas `config.properties` ni contraseñas al repositorio.