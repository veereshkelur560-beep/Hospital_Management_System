# Hospital Management System

A full-stack mini project using HTML5, Bootstrap 5, Vanilla JavaScript `fetch()`, Spring Boot REST API, Spring Data JPA and MySQL.

## Requirements
- Java 17+
- Maven 3.8+
- MySQL 8+

## Database setup
1. Start MySQL.
2. Run `src/main/resources/schema.sql` in MySQL Workbench or the MySQL command line. It creates `hospital_db` and the `patients` table.
3. Default connection is `jdbc:mysql://localhost:3306/hospital_db`, username `root`, blank password. If your MySQL credentials differ, set environment variables before running:
   - Windows PowerShell: `$env:DB_USERNAME="root"; $env:DB_PASSWORD="your_password"`
   - Optional URL: `$env:DB_URL="jdbc:mysql://localhost:3306/hospital_db?createDatabaseIfNotExist=true"`

## Run the application
From the project root:
```bash
mvn spring-boot:run
```
Open **http://localhost:8080/** in your browser. The frontend is served by Spring Boot from `src/main/resources/static/`; no separate frontend server is needed.

## Architecture
- Presentation: `PatientController` and `GlobalExceptionHandler`
- Business logic: `PatientService` / `PatientServiceImpl`
- Persistence: `PatientRepository extends JpaRepository`
- Database: MySQL `patients` table
- Frontend: `index.html`, `css/style.css`, `js/app.js`

## REST API
Base URL: `/api/v1/patients`

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| POST | `/api/v1/patients` | Create patient | 201 |
| GET | `/api/v1/patients` | List all patients | 200 |
| GET | `/api/v1/patients/{patientId}` | Get one patient | 200 |
| PUT | `/api/v1/patients/{patientId}` | Update patient | 200 |
| DELETE | `/api/v1/patients/{patientId}` | Delete patient | 204 |
| GET | `/api/v1/patients/reports/admissions?start=YYYY-MM-DD&end=YYYY-MM-DD` | Date-window report | 200 |
| GET | `/api/v1/patients/reports/ailment?ailment=fever` | Ailment keyword report | 200 |
| GET | `/api/v1/patients/reports/doctor?doctor=Dr%20Rao` | Assigned-doctor report | 200 |
| GET | `/api/v1/patients/reports/doctor-counts` | Patient count grouped by doctor | 200 |

## Example JSON for POST / PUT
```json
{
  "patientName": "Anita Rao",
  "age": 35,
  "gender": "Female",
  "admissionDate": "2026-11-29",
  "ailment": "Fever",
  "assignedDoctor": "Dr. Kumar"
}
```

## Validation and status handling
- Required fields are validated in the browser and backend DTO.
- Age must be an integer from 0 through 120.
- Missing patient IDs return 404; invalid inputs return 400.
- Create returns 201, normal reads/updates return 200, delete returns 204.
- The frontend checks `response.ok` and does not parse a JSON body for 204 responses.

## Evaluation evidence checklist
Take screenshots after running the application showing:
1. Main page with patient records.
2. Add patient form and successful creation.
3. Edit and delete operations.
4. Admission date, ailment and doctor reports.
5. MySQL `SELECT * FROM patients;` output.
6. Doctor count report.
## screenshots
<img width="1863" height="857" alt="image" src="https://github.com/user-attachments/assets/01113ce8-06af-4e7f-a0a1-935733bd2309" />
<img width="1716" height="330" alt="image" src="https://github.com/user-attachments/assets/ab49cb0f-a0da-46f7-9984-0100183c53b2" />
<img width="1677" height="250" alt="image" src="https://github.com/user-attachments/assets/a65beb67-79d7-485a-8304-b805a5937979" />






live link --
https://hospitalmanagementsystem-production-726c2ca1.up.railway.app/
