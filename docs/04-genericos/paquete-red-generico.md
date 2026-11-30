# Uso de programación genérica: `PaqueteRed<T>`

- **Ubicación:** `src/main/java/app/red/PaqueteRed.java`
- **Propósito:** envolver cualquier dato que viaja por la red junto con el nombre de la operación. Así el mismo tipo sirve para enviar texto, un identificador o cualquier otro valor sin escribir una clase distinta para cada caso.
- **Aplicación:** en el protocolo se usa `PaqueteRed<String>`, porque los datos viajan como texto. `Protocolo.aLinea` y `Protocolo.desdeLinea` convierten el paquete a una línea y viceversa.
- **Métodos:** `crear(operacion, datos)`, `getOperacion()` y `getDatos()`.