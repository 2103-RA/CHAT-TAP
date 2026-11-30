# CHAT TAP

Sistema de chat multiusuario cliente-servidor desarrollado en Java con JavaFX y base de datos MariaDB (XAMPP).

## Integrantes
- Raúl Alejandro Anaya Martínez
- Sauz — nombre completo pendiente

## Requisitos
- Java 17 o superior
- Maven
- XAMPP con MariaDB encendido
- Crear la base de datos importando el script `db/chat_db.sql`

## Cómo ejecutar
```bash
  mvn javafx:run
```

## Estructura del proyecto
```text
CHAT-TAP/
├── docs/
│   ├── 01-analisis/
│   ├── 02-diseno/
│   ├── 03-patrones/
│   ├── 04-genericos/
│   ├── 05-decisiones/
│   └── guias/
├── db/
│   └── chat_db.sql
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── app/
│   │   │       ├── Main.java
│   │   │       ├── modelo/
│   │   │       ├── dao/
│   │   │       ├── servicio/
│   │   │       ├── red/
│   │   │       └── controlador/
│   │   └── resources/
│   │       ├── vista/
│   │       └── estilos/
│   └── test/
│       └── java/
│           └── app/
├── pom.xml
├── README.md
└── .gitignore
```

## Ramas
| Rama | Descripción |
| --- | --- |
| `main` | Versión estable que se entrega |
| `develop` | Integración del trabajo terminado |
| `feature/...` | Una rama por funcionalidad, se fusiona a develop mediante Pull Request |

## Documentación
La carpeta `docs/` contiene los documentos correspondientes a cada etapa del proyecto.

La base de datos está documentada en `db/chat_db.sql`, con las tablas `usuario`, `sala`, `miembros_sala` y `mensaje`.