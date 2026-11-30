# Guía de usuario de CHAT TAP

Esta guía explica cómo usar CHAT TAP desde la aplicación de escritorio. Para instalarla y configurarla, consulta la guía de instalación.


## 1. Antes de empezar

- El servidor debe estar encendido antes de abrir la aplicación cliente.
- Necesitas MariaDB o MySQL con la base `chat_db` creada.
- La aplicación se conecta a `localhost` por el puerto 5000.

## 2. Crear una cuenta

1. En la pantalla de inicio, pulsa **Regístrate**.
2. Escribe los datos:
   - **Usuario**: de 3 a 30 caracteres, solo letras, números y guion bajo. Es único y es con el que otras personas te buscan.
   - **Nombre visible**: el nombre que se muestra en la aplicación.
   - **Contraseña**: mínimo 4 caracteres.
3. Pulsa **Registrar**. Si todo está bien, la aplicación te regresa a la pantalla de inicio de sesión.



Si el usuario ya existe o algún campo no cumple las reglas, la aplicación muestra un mensaje en la pantalla.

## 3. Iniciar sesión

1. Escribe tu usuario y tu contraseña.
2. Pulsa **Entrar**.



Si los datos son incorrectos, la aplicación lo indica. No se distingue si fue el usuario o la contraseña, por seguridad.

## 4. Iniciar un chat directo

1. Pulsa **Nuevo chat**.
2. Elige a la persona de la lista de usuarios.

Si ya tienen un chat, la aplicación abre ese mismo chat y no crea uno nuevo. En la lista de contactos aparece el nombre visible de la otra persona.



## 5. Crear un grupo

1. Pulsa **Nuevo grupo**.
2. Escribe el nombre del grupo. Es obligatorio.
3. Marca a las personas que quieres agregar.
4. Pulsa **Crear**.

El grupo aparece en la lista de contactos con su nombre. Todos los integrantes ven los mensajes nuevos cuando están conectados.

## 6. Enviar mensajes

1. Selecciona un contacto o un grupo.
2. Escribe en la caja de texto.
3. Pulsa **Enviar**.

Los mensajes se guardan cifrados en la base de datos. Al abrir la conversación, se carga el historial en orden de fecha.

## 7. Contador de mensajes no leídos

Cada contacto o grupo muestra cuántos mensajes nuevos tienes. El contador baja a cero cuando abres la conversación.

## 8. Enviar un archivo

1. Abre el chat o el grupo.
2. Pulsa **Adjuntar** y elige el archivo.
3. Espera a que aparezca en la conversación.

Reglas:

- El tamaño máximo es de **2 MB**. Si el archivo es más grande, la aplicación no lo envía.
- Los archivos se guardan en el servidor. Su nombre original se conserva al descargarlos.
- Los archivos no se cifran. Solo se cifran los mensajes de texto.



## 9. Descargar un archivo

1. Selecciona el archivo en la conversación.
2. Pulsa **Descargar archivo**.
3. Elige dónde guardarlo.

## 10. Cerrar sesión

Pulsa **Cerrar sesión** en la parte superior. Vuelves a la pantalla de inicio de sesión.

Nota: al cerrar sesión, el servidor deja de considerarte conectado cuando se cierra la conexión del socket. Por eso, si cierras la aplicación sin cerrar sesión, tu estado en el servidor puede tardar un poco en actualizarse.

## 11. Problemas frecuentes

| Problema | Qué revisar |
|---|---|
| No conecta con el servidor | ¿Está encendido el servidor? ¿El puerto 5000 está libre? |
| "No se encontró config.properties" | El archivo debe estar en la raíz del proyecto y llamarse exactamente `config.properties`. |
| El archivo no se envía | ¿Pesa más de 2 MB? |
| No aparecen mensajes nuevos | ¿Estás conectado? Cierra y vuelve a abrir la conversación. |
