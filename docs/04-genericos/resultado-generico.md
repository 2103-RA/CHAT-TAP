# Uso de Programación Genérica: `Resultado<T>`

## Ubicación
- **Paquete:** `app.modelo`
- **Archivo:** `src/main/java/app/modelo/Resultado.java`

## Propósito y justificación
En las capas de acceso a datos, servicios y controladores (autenticación, creación de salas, consulta de historial y envío de archivos), las operaciones pueden completarse correctamente devolviendo distintos tipos de objetos (`Usuario`, `Sala`, `List<Mensaje>`, `Boolean`) o fallar por validaciones de negocio o errores de conexión.

Sin programación genérica sería necesario devolver `null` (perdiendo el motivo del error), crear una clase envoltorio distinta por cada entidad o recurrir a `Object` con conversiones inseguras (*casting*). Mediante el tipo paramétrico `<T>`, `Resultado<T>` ofrece:

1. **Seguridad de tipos en tiempo de compilación:** el compilador valida el tipo exacto contenido en `getValor()`.
2. **Reutilización total:** una sola clase cubre las respuestas de todos los servicios y controladores del proyecto.
3. **Manejo explícito de errores:** separa de forma limpia el flujo exitoso (`Resultado.ok(valor)`) del flujo de error (`Resultado.fallo("mensaje")`) sin abusar de excepciones para validaciones comunes.

## Ejemplo de uso
```java
Resultado<Usuario> res = authService.iniciarSesion(username, password);
if (res.exito()) {
    Usuario usuario = res.getValor();
    // Abrir ventana principal
} else {
    mostrarAlerta(res.getError());
}
```