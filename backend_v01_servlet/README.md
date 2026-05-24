# ACGR Predial Servlet

Base inicial para resolver la prueba tecnica con `Servlet` puro, empaquetado `WAR`,
ejecucion sobre `Tomcat` y despliegue en `Render`.

Esta carpeta `backend_v01_servlet` esta pensada para abrirse directamente como proyecto en `VS Code`.

## Lo que ya queda listo

- Proyecto Maven con empaquetado `war`
- Servlet de salud en `/health`
- Endpoint real para `CU-001` en `/api/predial/estado-cuenta`
- Integracion JDBC con PostgreSQL
- Script SQL listo en `database/postgresql/001_init_predial.sql`
- Configuracion via `application.properties` y variables de entorno
- `Dockerfile` multi-stage para Render
- blueprint `Render` en el repo raiz apuntando a esta carpeta

## Estructura

```text
src/main/java/com/acgr/predial
  |- config/AppConfig.java
  |- model/PredialStatusResult.java
  |- repository/PostgresConnectionFactory.java
  |- repository/PredialStatusRepository.java
  |- service/PredialServiceException.java
  |- service/PredialStatusService.java
  |- util/JsonEscaper.java
  |- web/HealthServlet.java
  |- web/PredialStatusServlet.java
src/main/resources/application.properties
src/main/webapp/WEB-INF/web.xml
src/main/webapp/index.html
database/postgresql/001_init_predial.sql
docker/render-entrypoint.sh
Dockerfile
```

## Endpoints

- `GET /health`
- `GET /api/predial/estado-cuenta?codigoCatastral=0102030405&documento=1234567890`

## Despliegue en Render

1. Subir el repositorio a GitHub.
2. En Render, crear un Blueprint apuntando a este repositorio.
3. Render detectara [render.yaml](../render.yaml) en la raiz y construira el backend usando `backend_v01_servlet` como contexto Docker.
4. Render levantara:
   - un web service Docker con Tomcat
   - una base de datos PostgreSQL administrada
5. Abrir la base de datos creada en Render y ejecutar `database/postgresql/001_init_predial.sql`.
6. Validar el despliegue en `/health`.
7. Probar `GET /api/predial/estado-cuenta?codigoCatastral=0102030405&documento=1234567890`.

## Parametros que puedes cambiar al final

- En `render.yaml`:
  - `services[0].name`
  - `databases[0].name`
  - `databases[0].databaseName`
  - `region`
- En variables de entorno:
  - `APP_REQUIREMENT_ID`
  - `APP_USECASE_ID`
  - `DB_SCHEMA`
  - `DB_PROCEDURE_NAME`
  - `DB_SSL_MODE` solo si conectas desde una URL externa que lo requiera

Con el blueprint actual, `DATABASE_URL`, `DB_USER` y `DB_PASSWORD` se inyectan automaticamente desde Render Postgres.

## Notas

- Render expone el puerto por la variable `PORT`. El entrypoint ajusta Tomcat para usar ese valor.
- El servlet usa `CALL <schema>.<procedure>(?, ?, NULL, NULL, NULL)` para invocar el procedimiento de PostgreSQL.
- En esta maquina no hay `mvn` instalado globalmente, pero Render compila el proyecto dentro del contenedor usando la imagen oficial de Maven.
