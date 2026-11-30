# Registro de Decisiones

| # | Fecha | Decisión | Motivo |
|---|---|---|---|
| 1 | 2026-11-27 | Usar una sola tabla salas para chats individuales y grupales, con la columna es_grupo | Evita manejar dos tipos de conversación en la base de datos |
| 2 | 2026-11-27 | Usar MariaDB (XAMPP) como motor de base de datos | Es el entorno instalado; es compatible con MySQL |
| 3 | 2026-11-27 | Usar SHA-1 para contraseñas | Requisito académico; en un sistema real se recomendaría bcrypt o Argon2 |
| 4 | 2026-11-27 | Trabajar con ramas main, develop y feature/... | Permite avanzar por partes y revisar el trabajo de cada integrante |
| 5 | 2026-11-28 | Cifrar mensajes con AES/CBC/PKCS5Padding (IV aleatorio) y codificar en Base64 | Garantiza texto ASCII seguro en una sola línea sin romper el separador `|` del protocolo de red y preserva UTF-8 y emojis |