-- CHAT TAP: script de la base de datos


CREATE DATABASE chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chat_db;

-- 1. Usuarios. El username es el identificador único (como en Instagram o X).
CREATE TABLE usuario (
                         username VARCHAR(30) PRIMARY KEY,
                         nombre_usuario VARCHAR(100) NOT NULL,
                         password_sha1 CHAR(40) NOT NULL,
                         fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Salas. Chats individuales (es_grupo = FALSE, sin nombre) y grupos (es_grupo = TRUE, con nombre).
CREATE TABLE sala (
                      id_sala INT AUTO_INCREMENT PRIMARY KEY,
                      nombre_sala VARCHAR(100) NULL,
                      es_grupo BOOLEAN NOT NULL DEFAULT FALSE,
                      creada_por VARCHAR(30) NULL,
                      fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                      CONSTRAINT chk_nombre_sala CHECK (
                          (es_grupo = FALSE AND nombre_sala IS NULL) OR
                          (es_grupo = TRUE AND nombre_sala IS NOT NULL)
                          ),
                      FOREIGN KEY (creada_por) REFERENCES usuario(username)
                          ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Miembros de cada sala (muchos a muchos).
CREATE TABLE miembros_sala (
                               sala_id INT NOT NULL,
                               usuario_username VARCHAR(30) NOT NULL,
                               PRIMARY KEY (sala_id, usuario_username),
                               INDEX idx_miembros_usuario (usuario_username),
                               FOREIGN KEY (sala_id) REFERENCES sala(id_sala)
                                   ON DELETE CASCADE ON UPDATE CASCADE,
                               FOREIGN KEY (usuario_username) REFERENCES usuario(username)
                                   ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Mensajes. Tipo TEXTO o ARCHIVO. En ARCHIVO, contenido guarda "nombreOriginal|rutaGuardada".
CREATE TABLE mensaje (
                         id_mensaje INT AUTO_INCREMENT PRIMARY KEY,
                         sala_id INT NOT NULL,
                         remitente_username VARCHAR(30) NOT NULL,
                         contenido TEXT NOT NULL,
                         tipo ENUM('TEXTO', 'ARCHIVO') NOT NULL DEFAULT 'TEXTO',
                         fecha_envio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         INDEX idx_mensaje_sala_fecha (sala_id, fecha_envio),
                         FOREIGN KEY (sala_id) REFERENCES sala(id_sala)
                             ON DELETE CASCADE ON UPDATE CASCADE,
                         FOREIGN KEY (remitente_username) REFERENCES usuario(username)
                             ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;