# WeeMeet — Project Instructions & Guidelines

## 1. Language Preference
- **Always respond in English** for all chat outputs, explanations, and documentation.

## 2. Git Confirmation Policy (CRITICAL & NON-NEGOTIABLE)
- **NEVER** run `git commit`, `git push`, or `git merge` automatically, and never batch them together.
- **ALWAYS** pause and ask the user for explicit confirmation **one step at a time** before executing *any* git action.
- Wait for user approval before proceeding to the next git operation.

## 3. Tech Stack
- **Backend**: Spring Boot 2.7.18, Java 8 (`<java.version>1.8</java.version>`), Spring Data JPA, Spring MVC.
- **Database**: PostgreSQL (production/runtime) / H2 (local/fallback).
- **Frontend / Templates**: Thymeleaf, Bootstrap 5, FontAwesome.
- **Design System**: CoolAdmin Design System overlay located in `src/main/resources/static/themes/cooladmin/` (utilizing `.m-card`, CSS custom properties like `--m-surface`, `--m-border`, `--m-text`, and supporting light/dark modes).

## 4. Environment & Deployment
- **Packaging**: Apache Tomcat 9 WAR packaging (`weemeet.war`).
- **Deployment Path**: Deployed to Apache Tomcat webapps as `weemeet.war` (`/root/.sdkman/candidates/tomcat/current/webapps/weemeet.war`).
- **Tomcat ROOT**: Keep Tomcat's default official `ROOT` folder untouched (`webapps/ROOT`).

## 5. Dos and Don'ts
- **DO**:
  - Follow the CoolAdmin design system reference and tokens for UI components.
  - Ensure real-time multi-tab synchronization using lightweight JSON endpoints (e.g., `/meetings/api/status`) with context-path awareness (`/*[[@{...}]]*/`).
  - Ask for explicit, step-by-step confirmation for every git operation.
- **DON'T**:
  - Do **not** execute git commit, push, or merge without asking.
  - Do **not** import, reference, or depend on anything inside `_build_plan/` (temporary scaffolding artifacts).
  - Do **not** deploy the application as `ROOT.war`; always deploy as `weemeet.war`.
