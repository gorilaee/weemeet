# WeeMeet — Real-Time Team Progress & Meeting Noteker

WeeMeet is a production-grade, offline-ready web application built to track team progress reports and meeting notes in real-time. Designed to replace manual text-file meeting notes, it provides structured task tracking, PIC/member management, progress status updates, and audit trails.

## Tech Stack
- **Backend**: Spring Boot 2.7.18 (Java 8 compatible)
- **Database**: PostgreSQL (Managed strictly via Flyway versioned SQL scripts)
- **Database Migration**: Flyway
- **Frontend**: Thymeleaf, HTML5, Standalone CSS (100% offline-ready, no CDN dependencies)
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
Update `src/main/resources/application.properties` with your database and mail settings, or supply them via environment variables. **Never commit sensitive credentials or confidential files (like `notes.txt`) to version control.**

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/weemeet_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# STRICT DDL POLICY: Never use ddl-auto=update or create in production/offline servers.
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

---

## 2. How to Run & Deploy

### A. Local Development (Spring Boot Embedded Tomcat)
To run the app locally for development and testing:
```bash
mvn spring-boot:run
```
Access the application at `http://localhost:8080`.

### B. Production / Offline Server Deployment (Apache Tomcat 9.0.40)
To build a standalone WAR file and deploy it to Apache Tomcat 9.0.40:

1. **Package the WAR**:
   ```bash
   mvn clean package
   ```
   This generates `target/weemeet.war`.

2. **Deploy to Tomcat Webapps**:
   Copy the WAR file into Tomcat's `webapps` directory:
   ```bash
   cp target/weemeet.war /root/.sdkman/candidates/tomcat/current/webapps/weemeet.war
   ```

---

## 3. Starting and Stopping Apache Tomcat (SDKMAN)

To manage Apache Tomcat 9.0.40 using SDKMAN in your environment:

### Start Tomcat
Execute the Tomcat startup script:
```bash
/root/.sdkman/candidates/tomcat/current/bin/startup.sh
```
*(Or navigate to Tomcat bin and run `./startup.sh`)*

### Stop Tomcat
Execute the Tomcat shutdown script:
```bash
/root/.sdkman/candidates/tomcat/current/bin/shutdown.sh
```
*(Or navigate to Tomcat bin and run `./shutdown.sh`)*

---

## 4. Database Migration (Flyway Up / Down)

This project strictly avoids Hibernate DDL auto-generation (`ddl-auto=update` or `create`). All schema changes and data seeding are versioned and managed deterministically via **Flyway SQL migration scripts** located in `src/main/resources/db/migration/`.

### Migration Files
- `V1__init_schema.sql` — Creates relational tables (`users`, `tasks`, `meeting_sessions`, `task_histories`, `moderator_requests`).
- `V2__seed_data.sql` — Seeds PICs (team members) and initial tasks.

### Migrating Up (Applying Changes)
- **Automatic**: When Spring Boot starts up (either via `spring-boot:run` or deployed inside Tomcat), Flyway automatically checks the database schema version against migration files and applies any pending "Up" migrations.
- **Manual (via Maven Flyway Plugin)**:
  ```bash
  mvn flyway:migrate
  ```

### Migrating Down (Rollback / Reverting)
To run Flyway undo/rollback via Maven plugin:
```bash
mvn flyway:undo
```

---

## 5. Security & Offline Guarantee
- **Air-Gapped / Offline Ready**: All CSS and static assets are bundled locally under `src/main/resources/static/`. No external CDN calls are made.
- **No Credentials or Confidential Files in Git**: Database passwords, SMTP credentials, and confidential meeting notes (`notes.txt`) are excluded via `.gitignore` and never committed.
