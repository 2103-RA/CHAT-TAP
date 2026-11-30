# Diagramas de secuencia

## 1. Enviar un mensaje directo

Muestra qué pasa desde que el usuario A pulsa Enviar hasta que el usuario B lo ve en su pantalla.

```mermaid
sequenceDiagram
    actor A as Usuario A
    participant CA as ChatController (A)
    participant CLA as Cliente (A)
    participant MC as ManejadorCliente (A)
    participant CS as ChatService
    participant DB as MariaDB
    participant S as Servidor
    participant CLB as Cliente (B)
    participant CB as ChatController (B)

    A->>CA: Escribe texto y pulsa Enviar
    CA->>CLA: enviar MSG con idSala y texto en Base64
    CLA->>MC: Línea por socket
    MC->>CS: enviarMensaje(idSala, A, texto)
    CS->>CS: Verifica que A pertenezca a la sala
    CS->>DB: INSERT en mensaje (texto cifrado con AES)
    DB-->>CS: Mensaje guardado
    CS-->>MC: Resultado OK
    MC->>S: notificarMiembros(NUEVO_MENSAJE)
    S->>CLB: NUEVO_MENSAJE
    CLB->>CB: alRecibir(paquete)
    CB->>CB: Platform.runLater: agrega la línea a la conversación
    MC-->>CLA: RESPUESTA OK
```

## 2. Subir y descargar un archivo

```mermaid
sequenceDiagram
    actor A as Usuario A
    participant CA as ChatController (A)
    participant MC as ManejadorCliente (A)
    participant GA as GestorArchivos
    participant CS as ChatService
    participant S as Servidor
    participant CB as ChatController (B)
    participant MB as ManejadorCliente (B)
    actor B as Usuario B

    A->>CA: Elige archivo con FileChooser
    CA->>CA: Revisa tamaño (máximo 2 MB)
    CA->>MC: SUBIR_ARCHIVO con idSala, nombre y bytes en Base64
    MC->>GA: guardar(nombre, bytes)
    GA-->>MC: nombre UUID en archivos_recibidos/
    MC->>CS: registrarArchivo(idSala, A, nombre, nombreUUID)
    CS-->>MC: Mensaje tipo ARCHIVO
    MC->>S: NUEVO_ARCHIVO a miembros conectados
    S->>CB: NUEVO_ARCHIVO
    CB->>CB: Agrega el archivo a la lista de la conversación
    B->>CB: Pulsa Descargar y elige el archivo
    CB->>MB: DESCARGAR idMensaje
    MB->>CS: obtenerArchivo(idMensaje, B)
    MB->>GA: leer(nombreUUID)
    MB-->>CB: RESPUESTA con nombre original y bytes en Base64
    CB->>B: FileChooser para guardar
```
