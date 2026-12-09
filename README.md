# Aamjan – Citizen Grievance Redressal System
Aamjan is a full-stack citizen grievance redressal application designed to streamline grievance registration, tracking, officer assignment, and resolution.
The application provides role-based access for Citizens, Officers, and Admins.
## Tech Stack
| Layer | Technologies |
|---|---|
| Frontend | Angular, TypeScript, HTML, SCSS |
| Backend | Java 17, Spring Boot 3.3.2 |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Build Tools | Maven, npm |
| Other Tools | Git, GitHub, Postman |
## Project Structure
```text
E-Mitra-Fresh/
├── backend/
│   ├── src/
│   └── pom.xml
├── frontend/
│   └── aamjan-frontend/
├── docker-compose.yml
├── .gitignore
└── README.md
```
## Prerequisites
- Java 17 or later
- Maven
- Node.js and npm
- Angular CLI (optional; npm scripts are provided)
- PostgreSQL
- Git
## Database Setup
1. Install and start PostgreSQL.
2. Create the database:
```sql
CREATE DATABASE aamjan;
```
3. Configure the database password using the `DB_PASSWORD` environment variable.
For Windows PowerShell, in the terminal where you will run the backend:
```powershell
$env:DB_PASSWORD = "your_postgresql_password"
```
The backend database configuration is in:
`backend/src/main/resources/application.properties`
Default database URL:
`jdbc:postgresql://localhost:5432/aamjan`
Database username:
`postgres`
## Backend Setup
Open PowerShell in the project root:
```powershell
cd backend
mvn clean install
mvn spring-boot:run
```
Backend URL:
`http://localhost:8080`
Make sure `DB_PASSWORD` is configured in the same terminal before starting the backend.
## Frontend Setup
Open another PowerShell terminal:
```powershell
cd frontend/aamjan-frontend
npm install
npm start
```
Frontend URL:
`http://localhost:4200`
The API URL is configured in:
`frontend/aamjan-frontend/src/environments/environment.ts`
Default API URL:
`http://localhost:8080/api`
## User Roles
- **Citizen:** Register grievances, track their status, and submit feedback.
- **Officer:** View assigned grievances and update their progress.
- **Admin:** Manage users, assign officers, and review reports.
## Key Features
- JWT-based authentication
- Role-based access control
- Citizen grievance registration and tracking
- Officer assignment workflow
- Grievance status management
- Resolution proof submission
- Feedback system
- Admin dashboards and reports
## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | User registration |
| POST | `/api/auth/login` | User login |
| POST | `/api/grievances` | Submit a grievance |
| GET | `/api/grievances` | Retrieve grievances |
| PUT | `/api/grievances/{id}/status` | Update grievance status |
## Build and Test
Backend tests:
```powershell
cd backend
mvn test
```
Frontend production build:
```powershell
cd frontend/aamjan-frontend
npm run build
```
## Author
Poorvi Naveen

poorvinaveen31@gmail.com

Full Stack Developer

Infosys Springboard Virtual Internship Intern

Aamjan Project
