-- Base de datos para Chat Multiusuario

CREATE DATABASE IF NOT EXISTS chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chat_db;

-- 1. Tabla de Usuarios
CREATE TABLE IF NOT EXISTS usuario (
    username VARCHAR(50) PRIMARY KEY, -- El username funciona como el id unico
    nombre_usuario VARCHAR(100) NOT NULL,
    password_sha1 CHAR(40) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Tabla de Salas (Conversaciones directas y grupales)
CREATE TABLE IF NOT EXISTS sala (
    id_sala INT AUTO_INCREMENT PRIMARY KEY,
    nombre_sala VARCHAR(100) NULL, -- NULL si es chat individual, Nombre personalizado si es grupo
    es_grupo BOOLEAN NOT NULL DEFAULT FALSE,
    creada_por VARCHAR(50),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creada_por) REFERENCES usuario(username) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tabla de Miembros por Sala (Muchos a Muchos)
CREATE TABLE IF NOT EXISTS miembros_sala (
    sala_id INT NOT NULL,
    usuario_username VARCHAR(50) NOT NULL,
    PRIMARY KEY (sala_id, usuario_username),
    FOREIGN KEY (sala_id) REFERENCES sala(id_sala) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (usuario_username) REFERENCES usuario(username) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Tabla de Mensajes
CREATE TABLE IF NOT EXISTS mensaje (
    id_mensaje INT AUTO_INCREMENT PRIMARY KEY,
    sala_id INT NOT NULL,
    remitente_username VARCHAR(50) NOT NULL,
    contenido TEXT NOT NULL, -- Texto del mensaje o ruta/nombre del archivo guardado
    tipo VARCHAR(15) NOT NULL DEFAULT 'TEXTO', -- 'TEXTO', 'ARCHIVO', 'IMAGEN', 'PDF'
    fecha_envio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sala_id) REFERENCES sala(id_sala) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (remitente_username) REFERENCES usuario(username) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;