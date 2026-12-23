# WeeMeet — Real-Time Team Progress & Meeting Noteker

WeeMeet is a production-grade, offline-ready web application built to track team progress reports and meeting notes in real-time. Designed to replace manual text-file meeting notes, it provides structured task tracking, PIC/member management, parameter-driven task statuses, dedicated Admin Dashboards, and robust audit trails.

## Tech Stack & Architecture
- **Backend**: Spring Boot 2.7.18 (Java 8 / OpenJDK 8)
- **Database**: PostgreSQL (`localhost:5432/weemeet_db`)
- **ORM / JPA**: Spring Data Hibernate (`spring.jpa.hibernate.ddl-auto=none` — strict manual schema migration via SQL scripts)
- **Database Migrations**: 100% Manual Versioned SQL Scripts (Flyway completely removed)
- **Frontend & Themes**: Thymeleaf, Bootstrap 5.3.9, FontAwesome 7, CoolAdmin Theme Assets (100% offline-ready, zero external CDN dependencies except Rsms Inter font)
- **Build Tool**: Apache Maven (Packaging layout: `WAR`)
- **Server**: Apache Tomcat 9.0.40 (Managed via SDKMAN)

---

## 1. Project Features & Milestones

### Milestone 1: Core Meeting Dashboard & CRUD
- **Meeting Dashboard (`/`)**: Option 2 Per-User Kanban Swimlanes grouped by dynamic task statuses, allowing side-by-side team progress tracking during meetings.
- **Detailed PIC View**: Filter tasks by specific team members or progress statuses with intuitive select dropdowns and reset buttons.
- **Task Management**: Add new tasks with auto-assigned task numbers mapped to PICs, edit task titles, statuses, and meeting notes via modal dialogs, and delete tasks with theme-styled confirmation modals (`weemeetConfirmModal`).
- **Dark / Light Mode**: Instant header sun/moon theme toggle persisting user preference in `localStorage`.

### Milestone 2: Admin Dashboard & Parameterized Statuses
- **Admin Dashboard (`/admin`)**: Clean, collapsible sidebar navigation with dedicated management pages.
- **Team Members Management (`/admin/users`)**: Full CRUD operations for team members (Add, Edit, Delete) via Bootstrap 5 modal dialogs.
- **Task Statuses Management (`/admin/statuses`)**: Dynamic database-backed task status parameters with customizable badge styles and display order.
- **Custom Error Handling (`error.html`)**: Polished CoolAdmin-themed error page for 404/500/unhandled exceptions, replacing Tomcat default error pages.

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
Verify `src/main/resources/application.properties` targets your database. **Never commit credentials or confidential files (like `notes.txt`) to git.**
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

### Incremental Migrations (Without Recreating Database)
For normal incremental updates on existing databases, run new or unapplied migration scripts sequentially:
```bash
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V1__init_schema.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V2__seed_data.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V3__status_table.sql
psql -h localhost -U postgres -d weemeet_db -f src/main/resources/db/migration/V4__fix_badge_styles.sql
```

*(Note: If performing a complete fresh setup from scratch, you can use `setup-database.sh` which automates dropping/recreating the database, running all manual migration scripts, packaging the WAR, and deploying to Tomcat).*

---

## 4. Compiling and Deploying to Standalone Tomcat

### Step 1: Package the WAR File
Compile and package the project into a standalone WAR artifact using Maven:
```bash
mvn clean package -DskipTests
```
This generates `target/weemeet.war`.

### Step 2: Deploy to Tomcat `webapps`
Copy the compiled WAR file into Tomcat's `webapps` directory (leaving the default `ROOT` app untouched):
```bash
cp target/weemeet.war /root/.sdkman/candidates/tomcat/current/webapps/weemeet.war
```

---

## 5. Starting and Stopping Apache Tomcat (SDKMAN)

To manage Apache Tomcat 9.0.40 via SDKMAN:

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

## 6. Security & Offline Guarantee
- **Air-Gapped / Offline Ready**: All CSS, JS, and vendor assets (Bootstrap 5, FontAwesome, CoolAdmin theme) are bundled locally under `src/main/resources/static/`. No external CDN calls are made (except Rsms Inter font).
- **No Credentials in Git**: Database passwords and credentials are excluded via `.gitignore` and never committed.
- **Strict Manual DDL (`ddl-auto=none`)**: Hibernate never automatically alters database tables in production.
