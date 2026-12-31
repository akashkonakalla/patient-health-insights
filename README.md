# Patient Health Insights System

A full-stack healthcare application for managing patient records and coordinating follow-up activities. Built with **Java**, **Spring Boot**, **React**, and **MySQL**.

## Overview

Patient Health Insights System provides a centralized interface for working with patient information. The backend exposes RESTful endpoints and uses Spring Data JPA to persist application data in MySQL, while the React frontend provides the user-facing experience.

## Core Capabilities

- Create, retrieve, update, and delete patient records.
- Validate incoming patient data.
- Handle application errors through structured exception handling.
- Manage patient follow-up information.
- Explore and test backend endpoints through Swagger UI / OpenAPI documentation.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Persistence | Spring Data JPA, Hibernate |
| API | REST, Swagger UI, OpenAPI |
| Frontend | React.js |
| Database | MySQL |
| Development | Git, GitHub |

## Application Structure

The project separates the frontend interface from the Spring Boot backend. The backend is organized around the patient domain, REST API operations, persistence, and validation / error handling.

## Getting Started

### Prerequisites

- JDK 25
- MySQL Server for running the backend
- Git

### Clone the repository

```bash
git clone https://github.com/akashkonakalla/patient-health-insights.git
cd patient-health-insights
```

### Database configuration

Create a MySQL database named `patient_health_insights`, then configure the database connection in the backend's application configuration. Keep database passwords and other secrets in local environment-specific configuration; do not commit credentials.

### Run the application

From the repository root, run the following commands in PowerShell. The tests use an in-memory H2 database and can run before MySQL is configured.

```powershell
cd PatientHealthInsights
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw` in place of `.\mvnw.cmd`.

## API Documentation

Open [Swagger UI](http://localhost:8888/swagger-ui/index.html) after starting the backend.

| Method | Path | Success |
|---|---|---|
| GET | `/api/patients` | 200 with all patients |
| GET | `/api/patients/{id}` | 200 with one patient |
| POST | `/api/patients` | 201 with the created patient |
| PUT | `/api/patients/{id}` | 200 with the updated patient |
| DELETE | `/api/patients/{id}` | 204 with no body |

Use this JSON format for POST and PUT requests.

```json
{
  "name": "Example Patient",
  "age": 32,
  "disease": "Example condition"
}
```

Both text fields must contain non-whitespace characters and have a maximum length of 255. Age must be between 1 and 150 inclusive. Invalid request bodies return HTTP 400. GET, PUT and DELETE requests for a missing patient ID return HTTP 404.

The server assigns `id` and `registrationDate` and ignores these fields in request bodies. A successful POST returns the saved patient and a `Location` header pointing to the new record, such as `http://localhost:8888/api/patients/17`.

For a validation failure, read the `errors` object in the HTTP 400 response to display messages beside the affected fields. For example, sending an age of 0 with otherwise valid fields produces the following response excerpt.

```json
{
  "status": 400,
  "detail": "Patient validation failed.",
  "errors": {
    "age": "Age must be at least 1"
  }
}
```

An unreadable body, such as malformed JSON, returns a general `detail` message without field errors.

### Patient follow-ups

Send a POST request to `/api/follow-ups` with an existing patient ID and a date of today or later. Replace the example ID and date as needed.

```json
{
  "patientId": 17,
  "scheduledDate": "2030-01-15",
  "purpose": "Review results",
  "notes": "Bring records"
}
```

The purpose is required and can contain up to 255 characters. Notes are optional. A successful request returns HTTP 201 with the saved follow-up and a status of `PENDING`.

Use `GET /api/patients/{id}/follow-ups` to retrieve all follow-ups for one patient in ascending order by scheduled date, then ID. An existing patient without follow-ups returns an empty array. Both endpoints return HTTP 404 for a missing patient.

Deleting a patient with linked follow-ups returns HTTP 409 and preserves the records.

## Engineering Focus

This project demonstrates practical backend development concepts including REST API design, CRUD operations, relational persistence, input validation, and exception handling, alongside a React-based user interface.

## Author

**Akash Konakalla**

- GitHub: [@akashkonakalla](https://github.com/akashkonakalla)
- LinkedIn: [akashkonakalla](https://www.linkedin.com/in/akashkonakalla/)

---

If you find an issue or have a suggestion, feel free to open a GitHub issue.
