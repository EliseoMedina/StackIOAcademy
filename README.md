# Stack IO Academy — Sistema de Captación de Prospectos y Gestión de Campañas

Prototipo web en **Java 17** con **Servlets y JSP (Jakarta EE 10 / Tomcat 10.1)**, **JDBC directo (MySQL Connector/J 8.x)** y arquitectura multicapa estricta (`Presentación → Controlador → Servicio → DAO → MySQL`).

---

## Arquitectura del proyecto

```text
StackIOAcademy/
├── Dockerfile
├── pom.xml
├── stackio_db.sql
├── PRUEBAS.md
├── README.md
└── src/
    ├── main/
    │   ├── java/com/stackio/academy/
    │   │   ├── config/
    │   │   │   └── ConexionDB.java
    │   │   ├── modelo/
    │   │   │   ├── Campana.java
    │   │   │   ├── Curso.java
    │   │   │   ├── Interaccion.java
    │   │   │   ├── Prospecto.java
    │   │   │   ├── ReporteConversion.java
    │   │   │   └── UsuarioInterno.java
    │   │   ├── dao/
    │   │   │   ├── CampanaDAO.java
    │   │   │   ├── CursoDAO.java
    │   │   │   ├── InteraccionDAO.java
    │   │   │   ├── PersistenciaException.java
    │   │   │   ├── ProspectoDAO.java
    │   │   │   ├── ReporteDAO.java
    │   │   │   ├── UsuarioDAO.java
    │   │   │   └── impl/
    │   │   │       ├── CampanaDAOImpl.java
    │   │   │       ├── CursoDAOImpl.java
    │   │   │       ├── InteraccionDAOImpl.java
    │   │   │       ├── ProspectoDAOImpl.java
    │   │   │       ├── ReporteDAOImpl.java
    │   │   │       └── UsuarioDAOImpl.java
    │   │   ├── servicio/
    │   │   │   ├── AuthService.java
    │   │   │   ├── CampanaService.java
    │   │   │   ├── CursoService.java
    │   │   │   ├── InteraccionService.java
    │   │   │   ├── ProspectoService.java
    │   │   │   ├── ReporteService.java
    │   │   │   └── impl/
    │   │   │       ├── AuthServiceImpl.java
    │   │   │       ├── CampanaServiceImpl.java
    │   │   │       ├── CursoServiceImpl.java
    │   │   │       ├── InteraccionServiceImpl.java
    │   │   │       ├── ProspectoServiceImpl.java
    │   │   │       └── ReporteServiceImpl.java
    │   │   └── controlador/
    │   │       ├── AuthController.java
    │   │       ├── CampanaController.java
    │   │       ├── CursoController.java
    │   │       ├── FiltroAutenticacion.java
    │   │       ├── InteraccionController.java
    │   │       ├── ProspectoController.java
    │   │       └── ReporteController.java
    │   └── webapp/
    │       ├── WEB-INF/
    │       │   ├── web.xml
    │       │   └── jspf/navegacion.jspf
    │       ├── estilos.css
    │       ├── index.jsp
    │       ├── login.jsp
    │       ├── registro.jsp
    │       ├── campanas.jsp
    │       ├── prospectos.jsp
    │       └── reportes.jsp
    └── test/java/com/stackio/academy/
        ├── dao/ReporteDAOIntegrationTest.java
        └── servicio/
            ├── AuthServiceTest.java
            ├── ProspectoServiceTest.java
            └── ReporteServiceTest.java
```

---

## Usuarios de prueba (datos iniciales en `stackio_db.sql`)

| Usuario | Contraseña | Rol | Módulos autorizados |
|---|---|---|---|
| `asesor1` | `StackIO2026!` | `ASESOR` | `/campanas`, `/cursos`, `/prospectos`, `/interacciones` |
| `analista1` | `StackIO2026!` | `ANALISTA` | `/reportes` (incluye exportación CSV UTF-8) |

El formulario público de captación de prospectos (`/registro`) no requiere autenticación.

---

## Ejecución local paso a paso

### 1. Preparar la base de datos MySQL 8

Ejecuta el script `stackio_db.sql` en tu servidor MySQL 8:

```bash
mysql -u root -p < stackio_db.sql
```

Esto crea la base de datos `stackio_db`, las tablas (`curso`, `campana`, `prospecto`, `interaccion`, `usuario_interno`), la vista `vw_conversion_campana` y datos de ejemplo (2 cursos, 3 campañas y 30 prospectos).

### 2. Configurar variables de entorno

`ConexionDB` obtiene la conexión exclusivamente desde las variables `DB_URL`, `DB_USER` y `DB_PASS`:

**En Windows (PowerShell):**
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/stackio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER="root"
$env:DB_PASS="tu_clave_mysql"
```

**En Linux / macOS (Bash):**
```bash
export DB_URL="jdbc:mysql://localhost:3306/stackio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="root"
export DB_PASS="tu_clave_mysql"
```

### 3. Compilar, ejecutar pruebas y empaquetar el WAR

```bash
mvn clean test package
```

Esto genera el archivo `target/stackio-academy.war`.

> Si deseas ejecutar también la prueba de integración `ReporteDAOIntegrationTest` contra MySQL, asegúrate de tener `DB_URL`, `DB_USER` y `DB_PASS` exportadas en la misma terminal antes de correr `mvn test`.

### 4. Desplegar en Apache Tomcat 10.1

1. Copia `target/stackio-academy.war` dentro de `<TOMCAT_HOME>/webapps/ROOT.war` (o `stackio-academy.war`).
2. Asegúrate de iniciar Tomcat en la misma terminal donde definiste `DB_URL`, `DB_USER` y `DB_PASS`.
3. Abre en el navegador:
   - Formulario público: `http://localhost:8080/registro`
   - Acceso interno: `http://localhost:8080/login`

---

## Ejecución local con Docker

```bash
docker build -t stackio-academy:1.0 .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/stackio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
  -e DB_USER="root" \
  -e DB_PASS="tu_clave_mysql" \
  stackio-academy:1.0
```

---

## Despliegue en Google Cloud Run y Cloud SQL (MySQL 8)

### 1. Crear la instancia de Cloud SQL (MySQL 8.0)

```bash
gcloud sql instances create stackio-mysql \
  --database-version=MYSQL_8_0 \
  --tier=db-f1-micro \
  --region=us-central1

gcloud sql users set-password root --host=% --instance=stackio-mysql --password="CLAVE_SEGURA"
gcloud sql databases create stackio_db --instance=stackio-mysql --charset=utf8mb4
```

Importa `stackio_db.sql` mediante Cloud Storage o `gcloud sql connect stackio-mysql --user=root` ejecutando el script SQL.

### 2. Construir la imagen en Artifact Registry / Cloud Build

```bash
gcloud artifacts repositories create stackio-repo \
  --repository-format=docker \
  --location=us-central1

gcloud builds submit \
  --tag us-central1-docker.pkg.dev/TU_PROYECTO/stackio-repo/stackio-academy:1.0
```

### 3. Desplegar en Cloud Run conectado a Cloud SQL

Obtén el `CONNECTION_NAME` (`PROYECTO:us-central1:stackio-mysql`) con:

```bash
gcloud sql instances describe stackio-mysql --format="value(connectionName)"
```

Despliega el servicio pasando la conexión Unix socket de Cloud SQL en `DB_URL`:

```bash
gcloud run deploy stackio-academy \
  --image us-central1-docker.pkg.dev/TU_PROYECTO/stackio-repo/stackio-academy:1.0 \
  --region us-central1 \
  --allow-unauthenticated \
  --add-cloudsql-instances "PROYECTO:us-central1:stackio-mysql" \
  --set-env-vars "DB_URL=jdbc:mysql:///stackio_db?cloudSqlInstance=PROYECTO:us-central1:stackio-mysql&socketFactory=com.google.cloud.sql.mysql.SocketFactory&useSSL=false&characterEncoding=UTF-8" \
  --set-env-vars "DB_USER=root" \
  --set-env-vars "DB_PASS=CLAVE_SEGURA"
```

> **Nota para Cloud Run + Cloud SQL:** El conector oficial `mysql-socket-factory-connector-j-8` (`com.google.cloud.sql:mysql-socket-factory-connector-j-8`) puede añadirse al `pom.xml` si usas el socket factory de GCP, o bien conectarte usando el IP privado/VPC Connector con `jdbc:mysql://IP_PRIVADA:3306/stackio_db`.
