# Documento de Pruebas — Stack IO Academy

Registro de ejecución de pruebas unitarias (JUnit 5 con DAO simulados mediante interfaces) y prueba de integración JDBC sobre MySQL 8.

## Matriz de casos de prueba

| Tipo | Caso | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| Unitaria (`ProspectoServiceTest`) | `registrarProspectoCorreoInvalido`: registro con correo sin formato válido (`correo-sin-arroba`) | Lanza `IllegalArgumentException("Correo inválido")` y no persiste en el DAO | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`ProspectoServiceTest`) | `registrarProspectoCorreoDuplicado`: registro con correo existente ignorando mayúsculas/minúsculas | Lanza `IllegalStateException("El prospecto ya está registrado")` y mantiene un único registro | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`ProspectoServiceTest`) | `registrarProspectoExitoso`: registro con datos válidos aunque se envíe estado distinto | Persiste el prospecto con correo normalizado, teléfono limpio y estado inicial `NUEVO` | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`ReporteServiceTest`) | `calcularIndicadoresConCeros`: campaña con 0 prospectos y campaña con presupuesto 0 | No realiza división por cero; devuelve `0.00` en los indicadores afectados | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`ReporteServiceTest`) | `calcularIndicadoresYExportarCsv`: campaña con presupuesto 1500, 12 prospectos y 4 inscritos | Tasa `33.33`, costo/prospecto `125.00`, costo/inscrito `375.00` y fila CSV válida en UTF-8 | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`AuthServiceTest`) | `autenticarExitoso`: credenciales válidas verificadas con BCrypt | Retorna el usuario autenticado con rol `ASESOR` y `claveHash` oculto (`null`) | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`AuthServiceTest`) | `autenticarConHashInicialSql`: validación contra el hash BCrypt sembrado en `stackio_db.sql` | Autentica correctamente `asesor1` / `StackIO2026!` | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Unitaria (`AuthServiceTest`) | `autenticarClaveIncorrecta`: contraseña inválida frente al hash BCrypt | Retorna `Optional.empty()` denegando el acceso | Aprobada (`Tests run: 1, Failures: 0, Errors: 0`) |
| Integración (`ReporteDAOIntegrationTest`) | `consultarConversionEnMysql`: consulta real a `vw_conversion_campana` y filtrado por canal en MySQL 8 | Retorna campañas desde MySQL y todas coinciden con el canal filtrado | Aprobada contra `MySQL80` (`Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`) |

## Cómo ejecutar la prueba de integración con MySQL 8

1. Carga `stackio_db.sql` en tu instancia local o contenedor de MySQL 8.
2. Exporta las variables de entorno:
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/stackio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USER="root"
   $env:DB_PASS="tu_clave_mysql"
   ```
3. Ejecuta `mvn test`.
