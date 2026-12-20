<div align="center">

# 🏥 Hospital Bed Tracker

**A Spring Boot REST API for managing hospital wards, bed availability, patient admissions and discharges.**

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-HTTP_Basic-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

</div>

---

## 📖 Overview

Hospital Bed Tracker lets hospital staff see how many beds are free in each ward, admit and discharge patients, record clinical notes, and bulk-import admissions from a CSV file. Admins get a ward-occupancy dashboard endpoint with a GREEN / ORANGE / RED status per ward.

This project is a **migration of my earlier Java Swing + JDBC desktop prototype** into a layered Spring Boot backend (Spring Data JPA, validation, security, global error handling). The original desktop version is preserved on the [`legacy-swing`](https://github.com/Musaddiq2006/Hospital-Bed-Tracker/tree/legacy-swing) branch.

---

## 🛠 Tech Stack

| Area        | Technology                                                   |
| ----------- | ------------------------------------------------------------ |
| Language    | Java 25                                                      |
| Framework   | Spring Boot 4.2.0 (Spring Web MVC)                           |
| Persistence | Spring Data JPA + Hibernate, MySQL (`mysql-connector-j`)     |
| Security    | Spring Security: HTTP Basic + BCrypt, role-based access      |
| Validation  | Jakarta Bean Validation (`spring-boot-starter-validation`)   |
| Utilities   | Lombok                                                       |
| Build       | Maven (Maven Wrapper included, no Maven install needed)      |

---

## 🏗 Architecture

```
HTTP request ─► Controller ─► Service ─► Repository ─► MySQL (hbms_project)
                   │             │
                   │             └─ business rules + @Transactional
                   └─ validation (@Valid DTOs) + role checks (SecurityConfig)
```

```
src/main/java/com/lamu/hbms
├── model        # JPA entities & enums: User, Ward, PatientRecordEnum, Role, GenderEnum, PatientStatusEnum
├── repository   # Spring Data interfaces: UserRepo, WardRepo, PatientRecordRepo
├── dto          # Request/response records: AdmissionRequestDto, ClinicalUpdateRequestDto,
│                #   LoginRequestDto, AuthResponseDto, WardAnalyticsDto
├── exception    # Custom exceptions + GlobalExceptionHandler (@RestControllerAdvice)
├── service      # AuthService, WardService, PatientService (business logic)
├── controller   # AuthController, WardController, PatientController, AdminController
└── config       # SecurityConfig (BCrypt encoder, UserDetailsService, endpoint rules)
```

---

## ✨ Key Features

- **Optimistic locking on beds**: `Ward` carries a `@Version` field, so if two staff members try to take the last bed at the same moment, one succeeds and the other gets a `409 Conflict` instead of a wrong bed count.
- **Transactional operations**: `@Transactional` on admit (bed decrement + patient record saved together), discharge (status change + bed released), and CSV import (rolls back if a row fails).
- **Duplicate admission guard**: a contact number that is already `WAITING` or `ADMITTED` cannot be admitted again.
- **DTO validation**: request records use `@NotBlank`, `@NotNull`, `@Min` and `@Valid`; bad input returns `400`.
- **Global exception handling**: one `@RestControllerAdvice` maps domain exceptions to JSON errors (`404`, `409`, `400`).
- **Role-based HTTP Basic Auth**: passwords stored with BCrypt; roles `RECEPTIONIST`, `DOCTOR`, `ADMIN`.
- **Ward analytics**: occupancy percentage with status colour (`GREEN` < 70%, `ORANGE` < 90%, otherwise `RED`).
- **CSV batch import** of admissions and discharges.

---

## 🚀 Local Setup

### Prerequisites

- JDK 25
- MySQL running locally on port `3306`
- Git

### 1. Clone

```bash
git clone https://github.com/Musaddiq2006/Hospital-Bed-Tracker.git
cd Hospital-Bed-Tracker
```

### 2. Add your database credentials (no secrets in the repo)

Create a file named `.env` in the project root (it is already in `.gitignore`):

```properties
SPRING_DATASOURCE_USERNAME=your_mysql_username
SPRING_DATASOURCE_PASSWORD=your_mysql_password
```

Or export them as environment variables instead:

```bash
# Linux / macOS
export SPRING_DATASOURCE_USERNAME=your_mysql_username
export SPRING_DATASOURCE_PASSWORD=your_mysql_password

# Windows PowerShell
$env:SPRING_DATASOURCE_USERNAME="your_mysql_username"
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
```

The database `hbms_project` is created automatically (`createDatabaseIfNotExist=true`) and tables are generated by Hibernate (`ddl-auto=update`). The JDBC URL is in `src/main/resources/application.properties` if your MySQL is not on `localhost:3306`.

### 3. Run

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

The API starts on **http://localhost:8080**.

### 4. Create your first staff users

There is no sign-up endpoint or seed data yet, so insert staff once after the first run (tables exist by then). Generate a BCrypt hash (cost 10) for your chosen password with any BCrypt tool and paste it in:

```sql
USE hbms_project;
INSERT INTO staff_users (login_id, password, full_name, role, specialization) VALUES
  ('admin',  '<BCRYPT_HASH>', 'Admin User',  'ADMIN',        NULL),
  ('doc1',   '<BCRYPT_HASH>', 'Dr. Demo',    'DOCTOR',       'General Medicine'),
  ('recep1', '<BCRYPT_HASH>', 'Front Desk',  'RECEPTIONIST', NULL);
```

---

## 📡 API Reference

Protected endpoints use **HTTP Basic Auth** (`curl -u loginId:password`).

| Method   | Endpoint                               | Access                            | Description                                   |
| -------- | -------------------------------------- | --------------------------------- | --------------------------------------------- |
| `POST`   | `/api/auth/login`                      | Public                            | Check credentials, return staff profile       |
| `GET`    | `/api/auth/doctors`                    | Public                            | List all doctors                              |
| `GET`    | `/api/wards`                           | Public                            | List wards with total / vacant beds           |
| `GET`    | `/api/admin/analytics`                 | `ADMIN`                           | Occupancy % and status colour per ward        |
| `POST`   | `/api/admin/wards`                     | `ADMIN`                           | Create a ward (`201 Created`)                 |
| `DELETE` | `/api/admin/wards/{id}`                | `ADMIN`                           | Delete a ward (`204 No Content`)              |
| `POST`   | `/api/admin/import-csv`                | `ADMIN`                           | Bulk admit/discharge from a CSV file          |
| `POST`   | `/api/patients/admit`                  | `RECEPTIONIST`, `DOCTOR`, `ADMIN` | Admit a patient to a ward and doctor (`201`)  |
| `GET`    | `/api/patients/doctor/{loginId}/queue` | `RECEPTIONIST`, `DOCTOR`, `ADMIN` | Admitted patients assigned to a doctor        |
| `PUT`    | `/api/patients/{patientId}/clinical`   | `RECEPTIONIST`, `DOCTOR`, `ADMIN` | Update diagnosis, treatment, prescription     |
| `POST`   | `/api/patients/{patientId}/discharge`  | `RECEPTIONIST`, `DOCTOR`, `ADMIN` | Discharge a patient and free the bed          |

**Error responses** from the application are JSON like `{"error": "..."}`: `400` validation, `404` not found, `409` no vacant bed / duplicate admission / concurrent update. `401` (not logged in) and `403` (wrong role) are returned by Spring Security.

### Sample requests

```bash
# Public: list wards and doctors
curl http://localhost:8080/api/wards
curl http://localhost:8080/api/auth/doctors

# Check credentials
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"loginId": "doc1", "password": "YOUR_PASSWORD"}'

# Admin: create a ward
curl -u admin:YOUR_PASSWORD -X POST http://localhost:8080/api/admin/wards \
  -H "Content-Type: application/json" \
  -d '{"name": "ICU", "totalBeds": 10}'

# Admin: occupancy analytics
curl -u admin:YOUR_PASSWORD http://localhost:8080/api/admin/analytics

# Admit a patient (wardId and doctorId come from /api/wards and /api/auth/doctors)
curl -u recep1:YOUR_PASSWORD -X POST http://localhost:8080/api/patients/admit \
  -H "Content-Type: application/json" \
  -d '{
        "fullName": "Ravi Kumar",
        "age": 45,
        "gender": "MALE",
        "contactNumber": "9876543210",
        "address": "Hyderabad",
        "reasonForVisit": "Chest pain",
        "wardId": 1,
        "doctorId": 2
      }'

# Doctor: view queue, add clinical notes
curl -u doc1:YOUR_PASSWORD http://localhost:8080/api/patients/doctor/doc1/queue

curl -u doc1:YOUR_PASSWORD -X PUT http://localhost:8080/api/patients/1/clinical \
  -H "Content-Type: application/json" \
  -d '{"diagnosis": "Angina", "treatment": "Rest and monitoring", "prescription": "Aspirin 75mg"}'

# Discharge (releases the bed)
curl -u doc1:YOUR_PASSWORD -X POST http://localhost:8080/api/patients/1/discharge
```

### CSV import format

First row is a header and is skipped. Each row is `patientName,wardName,action`, where `wardName` matches an existing ward (case-insensitive) and `action` is `ADMIT` or `DISCHARGE`:

```csv
patientName,wardName,action
Asha Rao,ICU,ADMIT
Imran Khan,General,ADMIT
Asha Rao,ICU,DISCHARGE
```

```bash
curl -u admin:YOUR_PASSWORD -X POST http://localhost:8080/api/admin/import-csv \
  -F "file=@admissions.csv"
```

> Note: `ADMIT` rows create placeholder records, and `DISCHARGE` rows only adjust the ward's bed count. Full per-patient CSV handling is on the roadmap.

---

## 🧪 Tests

```bash
./mvnw test
```

Currently there is a Spring context-load test, which needs a reachable MySQL and the environment variables above. Unit tests for the service layer are planned (see below).

---

## 🗺 Planned v2 Improvements

- [ ] **Tighter RBAC**: clinical notes for `DOCTOR` only, doctors can see only their own queue, and `/api/auth/doctors` and `/api/wards` restricted as needed
- [ ] **Response DTOs for patient records**: stop returning JPA entities from the patient endpoints
- [ ] **Ward request DTO**: validate input with `@Valid` instead of binding the `Ward` entity
- [ ] **Expanded tests**: JUnit 5 + Mockito for `PatientService` / `WardService`, plus an H2 integration test for transaction rollback
- [ ] **Startup `DataSeeder`** for demo staff and wards, and **Swagger / OpenAPI** UI with Basic Auth
- [ ] Static HTML frontend and an optional Python FastAPI AI service (paused)

---

## 👨‍💻 Author

**Syed Musaddiq Ahmed**: [@Musaddiq2006](https://github.com/Musaddiq2006)

Computer Science undergraduate · Spring Boot · REST APIs · MySQL
