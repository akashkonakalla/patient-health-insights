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

- Java Development Kit
- Node.js and npm
- MySQL Server
- Git

### Clone the repository

```bash
git clone https://github.com/akashkonakalla/patient-health-insights.git
cd patient-health-insights
```

### Database configuration

Create a MySQL database named `patient_health_insights`, then configure the database connection in the backend's application configuration. Keep database passwords and other secrets in local environment-specific configuration; do not commit credentials.

### Run the application

Start the Spring Boot backend using the project wrapper if available, or from your IDE. Install frontend dependencies with `npm install` in the frontend directory and start the React development server using the script defined in its `package.json`.

> Exact run commands can vary with the project structure and local configuration.

## API Documentation

When the backend is running, use the configured Swagger UI endpoint to inspect and test the available REST API operations.

## Engineering Focus

This project demonstrates practical backend development concepts including REST API design, CRUD operations, relational persistence, input validation, and exception handling, alongside a React-based user interface.

## Author

**Akash Konakalla**

- GitHub: [@akashkonakalla](https://github.com/akashkonakalla)
- LinkedIn: [akashkonakalla](https://www.linkedin.com/in/akashkonakalla/)

---

If you find an issue or have a suggestion, feel free to open a GitHub issue.
