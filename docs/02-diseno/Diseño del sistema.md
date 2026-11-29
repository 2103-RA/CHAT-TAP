# Diseño del sistema

## Arquitectura MVC

| Capa | Responsabilidad | Componentes |
|------|-----------------|-------------|
| Modelo | Datos y reglas del negocio | `Usuario`, `Sala`, `Mensaje`, DAOs |
| Vista | Interfaz gráfica (JavaFX) | Pantallas de login, lista de salas y chat |
| Controlador | Recibe eventos de la vista y actualiza el modelo | `LoginController`, `ChatController` |

Flujo: la vista envía una acción al controlador → el controlador llama al modelo → el modelo notifica a la vista.

## Diagrama de clases (resumen)

```
Usuario 1 ---- * Mensaje * ---- 1 Sala
Sala * ---- * Usuario   (tabla de integrantes)
Mensaje
  - tipo: TEXTO | ARCHIVO
```

## Modelo de datos

**usuarios**
- id (PK), nombre, password_sha1

**salas**
- id (PK), nombre, es_grupo (booleano)

**sala_usuarios**
- sala_id (FK), usuario_id (FK)

**mensajes**
- id (PK), sala_id (FK), usuario_id (FK), tipo, contenido, fecha

## Diseño de clases principales

- **Usuario**: atributos de identidad y método para validar contraseña.
- **Sala**: nombre, tipo de chat y lista de integrantes.
- **Mensaje**: contenido, tipo, autor y fecha.
- **UsuarioDAO, SalaDAO, MensajeDAO**: operaciones CRUD sobre sus tablas.
- **ConexionBD**: obtiene la conexión única a MariaDB.
- **ChatController**: coordina envío, recepción y actualización de la vista.

## Vista y actualización

La vista se suscribe al modelo. Cuando llega un mensaje nuevo, el modelo notifica y la lista de mensajes se refresca sola.