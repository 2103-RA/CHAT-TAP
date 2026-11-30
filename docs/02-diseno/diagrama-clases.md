# Diagrama de clases

Diagrama de las clases principales del proyecto, organizadas por paquete. Se puede ver directamente en GitHub porque usa Mermaid.

```mermaid
classDiagram
    class Usuario {
        -String username
        -String nombreUsuario
        -String passwordSha1
        -LocalDateTime fechaRegistro
    }
    class Sala {
        -Integer idSala
        -String nombre
        -boolean esGrupo
        -String creadaPor
        +esChatDirecto() boolean
    }
    class Mensaje {
        -Integer idMensaje
        -Integer idSala
        -String remitenteUsername
        -String contenido
        -TipoMensaje tipo
        -LocalDateTime fechaEnvio
    }
    class TipoMensaje {
        <<enumeration>>
        TEXTO
        ARCHIVO
    }
    class Resultado~T~ {
        -T valor
        -String error
        +ok(T valor)$ Resultado~T~
        +fallo(String error)$ Resultado~T~
        +exito() boolean
    }

    class Repositorio~T, ID~ {
        <<interface>>
        +guardar(T entidad)
        +buscarPorId(ID id)
        +listarTodos()
        +eliminar(ID id)
    }
    class Conexion {
        -static Conexion instancia
        -String url
        +getInstancia()$ Conexion
        +nuevaConexion() Connection
    }
    class UsuarioDAO {
        +buscarPorId(String username)
        +autenticar(String username, String hash)
        +existeUsername(String username)
    }
    class SalaDAO {
        +buscarChatDirecto(String a, String b)
        +esMiembro(int idSala, String username)
        +listarMiembros(int idSala)
        +listarSalasDeUsuario(String username)
        +contarNoLeidos(int idSala, String username)
        +marcarComoLeida(int idSala, String username)
    }
    class MensajeDAO {
        +listarPorSala(int idSala)
    }

    class Cifrado {
        +hashSha1(String texto)$ String
        +cifrarAes(String texto)$ String
        +descifrarAes(String base64)$ String
    }
    class GestorArchivos {
        +tamanoPermitido(long bytes)$ boolean
        +limpiarNombre(String nombre)$ String
        +guardar(String nombreOriginal, byte[] datos) String
        +leer(String nombreGuardado) byte[]
    }
    class AutenticacionService {
        +iniciarSesion(String username, String password) Resultado~Usuario~
        +registrar(String username, String nombre, String password) Resultado~Usuario~
    }
    class ChatService {
        +obtenerOCrearChatDirecto(String a, String b) Resultado~Sala~
        +crearGrupo(String creador, String nombre, List miembros) Resultado~Sala~
        +enviarMensaje(int idSala, String remitente, String texto) Resultado~Mensaje~
        +historial(int idSala, String solicitante) Resultado~List~
        +registrarArchivo(int idSala, String remitente, String nombre, String guardado) Resultado~Mensaje~
        +obtenerArchivo(int idMensaje, String solicitante) Resultado~Mensaje~
    }

    class PaqueteRed~T~ {
        -String operacion
        -T datos
        +crear(String operacion, T datos)$ PaqueteRed~T~
        +getOperacion() String
        +getDatos() T
    }
    class Protocolo {
        <<utility>>
        +aLinea(PaqueteRed paquete)$ String
        +desdeLinea(String linea)$ PaqueteRed
        +codificar(String texto)$ String
        +decodificar(String base64)$ String
    }
    class Servidor {
        -ConcurrentHashMap conectados
        +iniciar(int puerto)
        +registrarConectado(String username, ManejadorCliente m)
        +quitarConectado(String username)
        +estaConectado(String username) boolean
        +enviarA(String username, String linea)
        +detener()
    }
    class ManejadorCliente {
        -String username
        +run()
        +procesar(String linea)
        +enviar(String linea)
        +cerrar()
    }
    class Cliente {
        -List observadores
        +conectar(String host, int puerto)
        +enviar(String linea)
        +iniciarEscucha()
        +agregarObservador(ObservadorMensajes o)
        +quitarObservador(ObservadorMensajes o)
        +desconectar()
    }
    class ObservadorMensajes {
        <<interface>>
        +alRecibir(PaqueteRed paquete)
        +alDesconectar()
    }

    class LoginController
    class RegistroController
    class ChatController

    Sala "1" --> "*" Mensaje : contiene
    Usuario "1" --> "*" Mensaje : envía
    Mensaje --> TipoMensaje
    Repositorio <|.. UsuarioDAO
    Repositorio <|.. SalaDAO
    Repositorio <|.. MensajeDAO
    UsuarioDAO ..> Conexion
    SalaDAO ..> Conexion
    MensajeDAO ..> Conexion
    ChatService --> SalaDAO
    ChatService --> MensajeDAO
    ChatService --> UsuarioDAO
    ChatService ..> Cifrado
    AutenticacionService --> UsuarioDAO
    ManejadorCliente --> ChatService
    ManejadorCliente --> AutenticacionService
    ManejadorCliente --> GestorArchivos
    ManejadorCliente --> Servidor
    Servidor "1" --> "*" ManejadorCliente
    Cliente "1" --> "*" ObservadorMensajes
    ObservadorMensajes <|.. LoginController
    ObservadorMensajes <|.. RegistroController
    ObservadorMensajes <|.. ChatController
    ChatController ..> Cliente
    ChatController ..> Protocolo
```
