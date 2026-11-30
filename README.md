# CHAT TAP

Sistema de chat multiusuario cliente-servidor desarrollado en Java, con interfaz en JavaFX y base de datos MariaDB (XAMPP).

## Integrantes

- Raúl Alejandro Anaya Martínez
- Emiliano Sauz García

## Materia

Tópicos Avanzados de Programación. Instituto Tecnológico Nacional de México, campus Celaya.

## Requisitos

- Java 17 o superior
- Maven
- XAMPP con MySQL/MariaDB encendido
- Base de datos creada con el script `db/chat_db.sql`
- Archivo `config.properties` en la raíz del proyecto (ver la guía de instalación)

## Cómo ejecutar

1. Ejecuta primero el servidor: `app.red.Servidor`.
2. Ejecuta después la aplicación: `app.Main`, o con `mvn javafx:run`.

## Estructura del proyecto

```text
CHAT-TAP/
├── archivos_recibidos/   Archivos recibidos (se crea al ejecutar; no se sube)
├── db/
│   └── chat_db.sql
├── docs/
│   ├── 01-analisis/
│   ├── 02-diseno/
│   ├── 03-patrones/
│   ├── 04-genericos/
│   ├── 05-decisiones/
│   └── guias/
├── src/
│   ├── main/
│   │   ├── java/app/
│   │   │   ├── Main.java
│   │   │   ├── modelo/
│   │   │   ├── dao/
│   │   │   ├── servicio/
│   │   │   ├── red/
│   │   │   └── controlador/
│   │   └── resources/
│   │       ├── vista/
│   │       └── estilos/
│   └── test/java/app/
├── config.example.properties
├── pom.xml
└── README.md
```

## Ramas

| Rama | Descripción |
|---|---|
| `main` | Versión estable que se entrega. |
| `develop` | Integración del trabajo terminado. |
| `feature/...` | Una rama por funcionalidad. Se fusiona a `develop` mediante Pull Request. |

## Documentación

La carpeta `docs/` contiene la documentación de cada etapa del proyecto. La base de datos está documentada en `db/chat_db.sql`, con las tablas `usuario`, `sala`, `miembros_sala` y `mensaje`.