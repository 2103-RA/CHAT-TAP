# Diagrama de base de datos (`chat_db`)

Modelo relacional en MariaDB, tal como está en `db/chat_db.sql`.

```mermaid
erDiagram
    USUARIO ||--o{ SALA : crea
    USUARIO ||--o{ MIEMBROS_SALA : pertenece
    SALA ||--o{ MIEMBROS_SALA : tiene
    SALA ||--o{ MENSAJE : contiene
    USUARIO ||--o{ MENSAJE : envia

    USUARIO {
        varchar username PK
        varchar nombre_usuario
        char password_sha1
        timestamp fecha_registro
    }
    SALA {
        int id_sala PK
        varchar nombre_sala "NULL en chat directo"
        boolean es_grupo
        varchar creada_por FK
        timestamp fecha_creacion
    }
    MIEMBROS_SALA {
        int sala_id PK, FK
        varchar usuario_username PK, FK
    }
    MENSAJE {
        int id_mensaje PK
        int sala_id FK
        varchar remitente_username FK
        text contenido
        enum tipo "TEXTO o ARCHIVO"
        timestamp fecha_envio
    }
```

## Reglas del modelo

- Un chat directo es una sala con `es_grupo = FALSE`, sin nombre, y dos miembros.
- Un grupo es una sala con `es_grupo = TRUE` y nombre obligatorio. La restricción `chk_nombre_sala` lo garantiza.
- En `mensaje`, `TEXTO` guarda el texto cifrado con AES y codificado en Base64. `ARCHIVO` guarda `nombreOriginal|nombreGuardado`, sin cifrar.
- Índices: `idx_mensaje_sala_fecha` (sala y fecha) para el historial, e `idx_miembros_usuario` para listar las salas de un usuario.
- Al borrar una sala o un usuario, sus mensajes y membresías se borran en cascada.
