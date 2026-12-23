# WeeMeet — Real-Time Team Progress & Meeting Noteker

WeeMeet is a production-grade, offline-ready web application built to track team progress reports and meeting notes in real-time. Designed to replace manual text-file meeting notes, it provides structured task tracking, PIC/member management, progress status updates, and audit trails.

## Tech Stack
- **Backend**: Spring Boot 2.7.18 (Java 8 compatible)
- **Database**: PostgreSQL (Managed strictly via Manual SQL execution & Flyway validation)
- **Database Migration**: Flyway (`ddl-auto=validate`)
- **Frontend**: Thymeleaf, HTML5, Standalone CSS & CoolAdmin Theme (100% offline-ready, zero external CDN dependencies)
- **Build Tool**: Apache Maven
- **Container / Server**: Apache Tomcat 9.0.40 (WAR deployment via SDKMAN)

---

## 1. Environment Setup

### Prerequisites
- Java Development Kit (JDK) 8 (Managed via SDKMAN)
- Apache Maven 3.6+
- Apache Tomcat 9.0.40 (Managed via SDKMAN at `/root/.sdkman/candidates/tomcat/current`)
- PostgreSQL 12+ (Running on `localhost:5432`)

### Database Creation
Create the PostgreSQL database before running or deploying the app:
```sql
CREATE DATABASE weemeet_db;
```

### Configuration (`application.properties`)
Update `src/main/resources/application.properties` with your database and mail settings. **Never commit sensitive credentials or confidential files (like `notes.txt`) to version control.**

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/weemeet_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# STRICT DDL POLICY: Never use ddl-auto=update or create. We use validate to ensure schema matches entity definitions.
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

---

## 2. Deployment & Migration Workflow (Manual SQL Migration)

In production and offline environments, database migrations are performed **manually** by executing versioned SQL scripts against PostgreSQL before deploying the WAR artifact.

### Step 1: Execute SQL Migration Scripts Manually
Before starting Tomcat or deploying the WAR file, run the versioned SQL scripts located in `src/main/resources/db/migration/` against your PostgreSQL database (`weemeet_db`):
- `V1__init_schema.sql` — Creates relational tables (`users`, `tasks`, `meeting_sessions`, `task_histories`, `moderator_requests`).
- `V2__seed_data.sql` — Seeds PICs (team members) and initial tasks.
- `V3__status_table.sql` — Creates and seeds dynamic parameter table for task statuses (`statuses`).
- `V4__fix_badge_styles.sql` — Configures status badge styling classes.

You can run them via `psql` or your preferred PostgreSQL client:
```bash
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V1__init_schema.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V2__seed_data.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V3__status_table.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V4__fix_badge_styles.sql
```

### Step 2: Package the WAR File
After manual database preparation, build the production WAR artifact:
```bash
mvn clean package -DskipTests
```
This generates `target/weemeet.war`.

### Step 3: Deploy WAR to Tomcat
Copy the compiled WAR file into Tomcat's `webapps` directory (leaving the default `ROOT` app untouched):
```bash
cp target/weemeet.war /root/.sdkman/candidates/tomcat/current/webapps/weemeet.war
```

---

## 3. Starting and Stopping Apache Tomcat (SDKMAN)

To manage Apache Tomcat 9.0.40 using SDKMAN:

### Start Tomcat
```bash
/root/.sdkman/candidates/tomcat/current/bin/startup.sh
```

### Stop Tomcat
```bash
/root/.sdkman/candidates/tomcat/current/bin/shutdown.sh
```

Access the application at `http://localhost:8080/weemeet/`.

---

## 4. Security & Offline Guarantee
- **Air-Gapped / Offline Ready**: All CSS, JS, and vendor assets (Bootstrap 5, FontAwesome, CoolAdmin theme) are bundled locally under `src/main/resources/static/`. No external CDN calls are made.
- **No Credentials or Confidential Files in Git**: Database passwords, SMTP credentials, and confidential meeting notes (`notes.txt`) are excluded via `.gitignore` and never committed.
- **Strict Validation Policy (`ddl-auto=validate`)**: Hibernate never automatically alters database tables. All schema updates are strictly governed by manual SQL migration scripts.
