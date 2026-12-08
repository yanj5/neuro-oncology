<<<<<<< HEAD
# neuro-oncology
Brain tumor database and application
=======
# Brain Tumor Database

Neuro-Oncology Database for the Department of Neurosurgery, University of Cincinnati.

A Spring Boot + Vaadin web application for browsing CPT codes, patients and pathology results, with simple predictive-analytics demos, role-based access, and a REST API with Swagger documentation.

> **Data notice:** the pathology records shipped in `src/main/resources/data/diagnosis-pathology.json` are synthetic. Do not commit real patient data (PHI) to this repository.

## Features

- **Home** with record counts for CPT, Patients and Pathology, and a link to the API docs
- **CPT codes** search by description
- **Patients** filter by name, date of birth, vital status and CPT code; CPT chips with description tooltips; click an ID to see pathology details
- **Pathology** results with a patient details popup
- **Predictive Analytics** similar-patient finder and a tumor grade / type classifier (Naive Bayes with leave-one-out accuracy)
- **AI Search** plain-English patient search (rule-based, no external service)
- **Clinical Trials** placeholder view
- **Users** (admin) list, add, delete, change role
- **System** (admin) live health, memory, database and cache status, plus actuator links
- Login, sign-up, logout, and self-service password change
- Column sorting, resizable columns, pagination (50 rows per page)
- Swagger UI for the REST services

## Tech stack

| Area | Technology |
|---|---|
| Language / build | Java 21, Maven |
| Framework | Spring Boot 4.1.x (Spring Security 7, Spring Data JPA) |
| UI | Vaadin 25 (Flow) |
| Database | Microsoft SQL Server |
| API docs | springdoc OpenAPI / Swagger UI |
| Caching | Spring Cache + Caffeine |
| Monitoring | Spring Boot Actuator, Micrometer |

## Roles

| Role | Access |
|---|---|
| `ADMIN` | All pages, including Users and System |
| `RESEARCHER` | All pages except Users and System |
| `PHYSICIAN` | All pages except Users, System and API docs |
| `USER` | Home, Patients, Pathology, CPT, and API docs (no Predictive Analytics, AI Search, Clinical Trials, Users, System) |

New accounts created through sign-up are `USER`. An admin can change roles from the Users page.

## Getting started

### Prerequisites

- JDK 25 (or the version set in `pom.xml`)
- Maven 3.9+
- Access to a SQL Server database containing the CPT, PATIENT, and PATIENT_CPT tables

### Configuration

Do **not** commit credentials. Provide them through environment variables or an external properties file.

`src/main/resources/application.properties` (example):

```properties
spring.datasource.url=jdbc:sqlserver://<host>:1433;databaseName=<db>;encrypt=true;trustServerCertificate=true
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=none

vaadin.url-mapping=/ui/*

management.endpoints.web.exposure.include=health,info,metrics,caches,loggers,threaddump
management.endpoint.health.show-details=when-authorized
management.endpoint.health.roles=ADMIN
```

Set the variables before starting:

```powershell
$env:DB_USER = "<user>"
$env:DB_PASSWORD = "<password>"
```

### User accounts

Accounts are stored in a plain file, `data/users.txt`, one per line:

```
username:bcryptHash:ROLE:email
```

Passwords are BCrypt hashes. The file is created and updated by the app (sign-up, Users page, change password). To start with an account, create the file with one admin line, or sign up and then promote the account by editing its role. This file-based store is intended for demo/dev use. `data/users.txt` is excluded from Git (see below).

### Run

```powershell
mvn spring-boot:run
```

Then open:

| URL | Purpose |
|---|---|
| `http://localhost:8080/ui/` | Application |
| `http://localhost:8080/swagger-ui.html` | API documentation |
| `http://localhost:8080/actuator/health` | Health check |

### Build

```powershell
mvn -Pproduction clean package
java -jar target/braintumor-*.jar
```

The `production` profile builds the optimized Vaadin front end.

## REST API

| Endpoint | Description |
|---|---|
| `GET /api/cpt` | All CPT codes |
| `GET /api/cpt/count` | Number of CPT codes |
| `GET /api/cpt/search?desc=...` | Search CPT codes by description |
| `/api/patient/**` | Patient queries |
| `/api/pathology/**` | Pathology queries |

The API is currently open (`/api/**` is permitted without login). Add authentication (for example JWT or OAuth2) before exposing it beyond a trusted network.

## Project structure

```
src/main/java/com/uchealth/braintumor
  config/        Cache and OpenAPI configuration
  controller/    REST controllers
  model/         JPA entities (CPT, Patient, DiagnosisPathology)
  repository/    Spring Data repositories
  service/       Business logic, similarity and classifier services
  security/      SecurityConfig, UserStore, roles
  util/          JSON loading
  view/          Vaadin views and shared UI components
src/main/resources
  META-INF/resources/   app.css, images
  data/                 diagnosis-pathology.json (synthetic)
```

## Notes

- **Pathology data** is read from JSON once at startup; restart after editing it. New records need a unique `id`.
- **Caching:** Caffeine (500 entries, 10-minute expiry) is configured in `CacheConfig`. Annotate service methods with `@Cacheable` to use it. Changes made directly in the database appear after the entries expire.
- **Sessions** and caches are held in memory, so run a single instance (or use sticky sessions).
- **Production readiness:** before production use, add API authentication, audit logging, a database-backed user store, HTTPS, and review PHI handling requirements with your security and privacy office.

## Docker (optional)

Build the JAR first, then:

```powershell
docker build -t braintumor:dev .
docker run -d -p 8080:8080 -e DB_USER=<user> -e DB_PASSWORD=<password> -v braintumor-data:/app/data braintumor:dev
```

## Suggested `.gitignore` entries

```
target/
.settings/
.classpath
.project
data/users.txt
application-*.properties
*.tar
```

## Contact

Department of Neurosurgery, University of Cincinnati
>>>>>>> 7fef657 (Initial commit: Brain Tumor Database (Spring Boot + Vaadin))
