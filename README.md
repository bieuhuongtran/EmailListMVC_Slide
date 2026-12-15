# Email List MVC – HikariCP + PostgreSQL

Murach Email List MVC using Java 17, Servlet/JSP, JDBC and HikariCP. Subscriber records are stored in PostgreSQL and survive application restarts. The existing survey exercise is available at `/survey`.

## Features

- Collects email, first name, and last name.
- Validates required fields and email format on the server.
- Saves records with a JDBC prepared statement through a bounded HikariCP pool.
- Rejects case-insensitive duplicate email addresses with an inline error.
- Escapes submitted values in JSP output.
- Creates the table and unique email index on first valid submission. `schema.sql` is also provided for manual setup.

## Local build

Requirements: Java 17+, Maven 3.9+ and PostgreSQL.

Configure `DB_JDBC_URL`, `DB_USERNAME`, and `DB_PASSWORD`, then run:

```powershell
mvn clean package
```

For `DB_JDBC_URL`, use a JDBC URL such as `jdbc:postgresql://localhost:5432/email_list`. The app also accepts a provider `DATABASE_URL` in `postgres://...` or `postgresql://...` format. Do not commit credentials.

Deploy `target/email-list-mvc.war` to Tomcat 9, or run with Docker:

```sh
docker build -t huong-email-list-mvc .
docker run --rm -p 8080:8080 -e DB_JDBC_URL=jdbc:postgresql://host:5432/email_list -e DB_USERNAME=... -e DB_PASSWORD=... huong-email-list-mvc
```

Open `http://localhost:8080/`.

## Render

`render.yaml` defines a free Docker web service named `huong-email-list-mvc` and a free PostgreSQL database. The Blueprint passes the generated `DATABASE_URL` to the app. A free Render Postgres database expires after 30 days; upgrade it or use a persistent external PostgreSQL provider for longer-lived data.

The free web instance can sleep when idle. The first request after idle may take longer to respond.
