#!/usr/bin/env bash
# ==============================================================================
# WeeMeet Fresh Setup & Deployment Script for Production / Dev Servers
# ==============================================================================
set -e

DB_NAME="weemeet_db"
DB_USER="postgres"
DB_HOST="localhost"
DB_PORT="5432"

echo "=========================================="
echo "0. Stopping Apache Tomcat..."
echo "=========================================="
if [ -d "/root/.sdkman/candidates/tomcat/current" ]; then
    "/root/.sdkman/candidates/tomcat/current/bin/shutdown.sh" || true
    sleep 2
fi

echo "=========================================="
echo "1. Recreating PostgreSQL Database ($DB_NAME)..."
echo "=========================================="
# Terminate existing connections to weemeet_db
psql -h "$DB_HOST" -U "$DB_USER" -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '$DB_NAME' AND pid <> pg_backend_pid();" || true

psql -h "$DB_HOST" -U "$DB_USER" -c "DROP DATABASE IF EXISTS $DB_NAME;"
psql -h "$DB_HOST" -U "$DB_USER" -c "CREATE DATABASE $DB_NAME;"

echo "=========================================="
echo "2. Executing Manual SQL Migration Scripts..."
echo "=========================================="
psql -h "$DB_HOST" -U "$DB_USER" -d "$DB_NAME" -f src/main/resources/db/migration/V1__init_schema.sql
psql -h "$DB_HOST" -U "$DB_USER" -d "$DB_NAME" -f src/main/resources/db/migration/V2__seed_data.sql
psql -h "$DB_HOST" -U "$DB_USER" -d "$DB_NAME" -f src/main/resources/db/migration/V3__status_table.sql
psql -h "$DB_HOST" -U "$DB_USER" -d "$DB_NAME" -f src/main/resources/db/migration/V4__fix_badge_styles.sql

echo "=========================================="
echo "3. Packaging WAR file via Maven..."
echo "=========================================="
mvn clean package -DskipTests

echo "=========================================="
echo "4. Deploying WAR to Apache Tomcat..."
echo "=========================================="
if [ -d "/root/.sdkman/candidates/tomcat/current" ]; then
    TOMCAT_WEBAPPS="/root/.sdkman/candidates/tomcat/current/webapps"
    TOMCAT_BIN="/root/.sdkman/candidates/tomcat/current/bin"

    echo "Copying weemeet.war to Tomcat webapps..."
    cp target/weemeet.war "$TOMCAT_WEBAPPS/weemeet.war"

    echo "Starting Tomcat..."
    "$TOMCAT_BIN/startup.sh"
    echo "Tomcat deployed successfully at http://localhost:8080/weemeet/"
else
    echo "Tomcat path not found via SDKMAN. WAR file is ready at target/weemeet.war"
fi

echo "=========================================="
echo "Fresh setup and deployment completed successfully!"
echo "=========================================="
