# Registro de Pruebas JUnit — CHAT-TAP

Resumen de las pruebas unitarias e integración en `C:\Users\rulal\Documents\A-TAP\CHAT-TAP\src\test\java\app`.

## Resumen general

| Paquete | Clase de prueba | Cantidad de `@Test` |
| --- | --- | --- |
| `app.dao` | [DaoTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/dao/DaoTest.java) | 2 |
| `app.modelo` | [ModeloTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/modelo/ModeloTest.java) | 6 |
| `app.red` | [ArchivosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/ArchivosTest.java) | 2 |
| `app.red` | [LoginTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/LoginTest.java) | 1 |
| `app.red` | [PaqueteRedTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/PaqueteRedTest.java) | 1 |
| `app.red` | [ProtocoloTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/ProtocoloTest.java) | 3 |
| `app.red` | [RedTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/RedTest.java) | 1 |
| `app.servicio` | [CifradoTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/CifradoTest.java) | 4 |
| `app.servicio` | [GestorArchivosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/GestorArchivosTest.java) | 10 |
| `app.servicio` | [ServiciosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/ServiciosTest.java) | 4 |
| **Total** | **10 clases** | **34** |

---

## Detalle por paquete y clase

### `app.dao`

#### [DaoTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/dao/DaoTest.java)
- `@AfterEach` `limpiarDatosPrueba()`
- `singletonDevuelveMismaInstanciaYConecta()`
- `crudCompletoUsuarioSalaYMensaje()`

---

### `app.modelo`

#### [ModeloTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/modelo/ModeloTest.java)
- `salaNoGrupalEsChatDirecto()`
- `salaGrupalNoEsChatDirecto()`
- `salaAgregaMiembrosSinDuplicados()`
- `resultadoFalloDevuelveExitoFalseYMensajeError()`
- `resultadoOkDevuelveExitoTrueYValor()`
- `mensajeConservaTipoYDatos()`

---

### `app.red`

#### [ArchivosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/ArchivosTest.java)
- `@BeforeEach` `arrancar()`
- `@AfterEach` `limpiar()`
- `clienteSubeArchivoYOtroLoDescargaIgual()`
- `archivoMayorA2MbEsRechazado()`

#### [LoginTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/LoginTest.java)
- `@AfterEach` `limpiar()`
- `registroYLoginFuncionanPorRed()`

#### [PaqueteRedTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/PaqueteRedTest.java)
- `crearPaqueteYLeerDatos()`

#### [ProtocoloTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/ProtocoloTest.java)
- `aLineaYDesdeLineaSonInversos()`
- `codificarYDecodificarConservanBarrasYEmojis()`
- `desdeLineaSinSeparadorLanzaExcepcion()`

#### [RedTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/red/RedTest.java)
- `dosClientesSeConectanYClienteARecibeRespuestaEnMayusculas()`

---

### `app.servicio`

#### [CifradoTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/CifradoTest.java)
- `hashSha1EsDeterministaYHexadecimal()`
- `cifrarYDescifrarAesDevuelveTextoOriginal()`
- `cifrarYDescifrarAesConservaEmojisCompletos()`
- `cifrarMismoTextoProduceSalidaBase64ValidaYDistintaPorIv()`

#### [GestorArchivosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/GestorArchivosTest.java)
- `@AfterEach` `limpiar()`
- `tamanoPermitidoAceptaDentroDeLimite()`
- `tamanoPermitidoRechazaCeroNegativoYExceso()`
- `limpiarNombreEliminaCaracteresProhibidos()`
- `limpiarNombreDevuelveArchivoSiVacio()`
- `limpiarNombreLimitaA100Caracteres()`
- `guardarYLeerDevuelveMismosBytes()`
- `guardarConservaExtension()`
- `guardarSinExtensionFunciona()`
- `leerRechazaNombresConRuta()`
- `leerArchivoInexistenteLanzaExcepcion()`

#### [ServiciosTest.java](file:///C:/Users/rulal/Documents/A-TAP/CHAT-TAP/src/test/java/app/servicio/ServiciosTest.java)
- `@AfterEach` `limpiar()`
- `registrarValidaCamposVaciosFormatoYDuplicados()`
- `iniciarSesionValidaCredenciales()`
- `chatDirectoGrupoYMensajesCifradosFuncionan()`
- `usuarioNoMiembroNoPuedeEnviarNiLeerMensajes()`
