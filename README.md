# WeeMeet — Real-Time Team Progress & Meeting Noteker

WeeMeet is a production-grade, offline-ready web application built to track team progress reports and meeting notes in real-time. It provides structured task tracking, PIC/member management, parameter-driven task statuses, secure moderator approval workflows via email, live session controls, and comprehensive audit trail reporting.

## Tech Stack & Architecture
- **Backend**: Spring Boot 2.7.18 (Java 8 / OpenJDK 8)
- **Database**: PostgreSQL (`localhost:5432/weemeet_db`)
- **ORM / JPA**: Spring Data Hibernate (`spring.jpa.hibernate.ddl-auto=none` — strict manual schema migration via SQL scripts)
- **Database Migrations**: 100% Manual Versioned SQL Scripts (`V1` through `V7`)
- **Mail Service**: Database-driven SMTP mail configuration instantiated at runtime via `JavaMailSenderImpl`
- **Frontend & Themes**: Thymeleaf, Bootstrap 5.3.9, FontAwesome 7, CoolAdmin Theme Assets (100% offline-ready, supporting light/dark modes)
- **Build Tool**: Apache Maven (Packaging layout: `WAR`)
- **Server**: Apache Tomcat 9.0.40 (Managed via SDKMAN)

---

## 1. Project Features & Milestones

### Milestone 1: Core Meeting Dashboard & CRUD
- **Meeting Dashboard (`/`)**: Kanban swimlanes grouped by dynamic task statuses for team progress tracking.
- **Detailed PIC View**: Filter tasks by specific team members with clean modal detail views showing role and tasks.
- **Task Management**: Add new tasks, edit task titles, statuses, and meeting notes via modal dialogs with theme-styled confirmation modals.

### Milestone 2: Admin Dashboard & Parameterized Statuses
- **Admin Dashboard (`/admin`)**: Collapsible sidebar navigation with dedicated management pages.
- **Team Members Management (`/admin/users`)**: Full CRUD operations for team members (Add, Edit, Delete).
- **Task Statuses Management (`/admin/statuses`)**: Dynamic database-backed task status parameters with customizable badge styles.

### Milestone 3: Moderator Request, Email Approval & Task Editing
- **Unauthenticated Meeting Start**: Public dashboard meeting start request button dispatching approval emails to the Head of Department.
- **Database-Driven SMTP Configuration**: Dynamic runtime SMTP server configuration stored in the database.
- **Secure Email Approval Workflow**: Unique UUID token generation (`ModeratorRequest`), single-use token validation (`APPROVED` → `USED`), and cancellation support (`/meetings/cancel-request`).
- **Real-Time Meeting Controls & Task Editing**: Active moderator capabilities to update task statuses and notes during live meeting sessions with multi-tab synchronization (`/meetings/api/status`).

### Milestone 4: Audit Trail, Meeting History & Report Exports
- **Meeting Session History Archive (`/meetings/history`)**: Past meeting session archives with human-readable duration formatting (`X hour Y minute Z second`).
- **Detailed Meeting Session Views (`/meetings/history/{id}`)**: Structured audit logs tracking task additions, edits, status movements, and deletions with explicit PIC name and task number.
- **Executive Progress Reports & CSV Exports (`/meetings/export/report` & `/meetings/export/csv`)**: Task progress summaries sorted by PIC Name and Task Number, with timestamped filenames (`WeeMeet - Executive Progress Report - yyyymmddhhmmss`) and portrait/landscape print styling.

---

## 2. Local Environment Setup

### Prerequisites
- Java Development Kit (JDK) 8 (Managed via SDKMAN)
- Apache Maven 3.6+
- Apache Tomcat 9.0.40 (Managed via SDKMAN at `/root/.sdkman/candidates/tomcat/current`)
- PostgreSQL 12+ (Running on `localhost:5432`)

### Database Creation
Create the PostgreSQL database once for initial setup:
```bash
psql -h localhost -U postgres -c "CREATE DATABASE weemeet_db;"
```

### Configuration (`application.properties`)
Verify `src/main/resources/application.properties` targets your database. **Never commit credentials or confidential files to git.**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/weemeet_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# STRICT DDL POLICY: ddl-auto=none ensures Hibernate does not automatically generate or alter tables. All migrations are strictly manual.
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=false
```

---

## 3. Database Migration Workflow (Manual SQL Execution)

This project **does not use Flyway or automatic DDL updates (`ddl-auto=update`/`create`)**. All schema changes and seeds are managed via versioned SQL scripts located in `src/main/resources/db/migration/`.

### Execute Migration Scripts Sequentially
```bash
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V1__init_schema.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V2__seed_data.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V3__status_table.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V4__fix_badge_styles.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V5__mail_config.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V6__alter_moderator_requests_user_null.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V7__audit_trail_and_history.sql
```

---

## 4. Compiling and Deploying to Standalone Tomcat

### Step 1: Package the WAR File
Compile and package the project into a standalone WAR artifact using Maven:
```bash
mvn clean package -DskipTests
```
This generates `target/weemeet.war`.

### Step 2: Deploy to Tomcat `webapps`
Copy the compiled WAR file into Tomcat's `webapps` directory as `weemeet.war` (**leaving Tomcat's default official `ROOT` folder untouched**):
```bash
cp target/weemeet.war /root/.sdkman/candidates/tomcat/current/webapps/weemeet.war
```

---

## 5. Starting and Stopping Apache Tomcat (SDKMAN)

### Start Tomcat
```bash
/root/.sdkman/candidates/tomcat/current/bin/startup.sh
```

### Stop Tomcat
```bash
/root/.sdkman/candidates/tomcat/current/bin/shutdown.sh
```

Access the deployed application at:
`http://localhost:8080/weemeet/`

---

## 6. Security & Guidelines
- **Air-Gapped / Offline Ready**: All CSS, JS, and vendor assets (Bootstrap 5, FontAwesome, CoolAdmin theme) are bundled locally under `src/main/resources/static/`.
- **No Credentials in Git**: Database passwords and credentials are excluded via `.gitignore`.
- **Strict Manual DDL (`ddl-auto=none`)**: Hibernate never automatically alters database tables.
- **Deployment Rule**: Always deploy as `weemeet.war` (never as `ROOT.war`).
