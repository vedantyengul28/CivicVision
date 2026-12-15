# CivicVision – Citizen Grievance Redressal System

CivicVision is a full-stack web application designed to streamline citizen grievance registration, tracking, and resolution.  
It provides role-based access for **Citizens**, **Officers**, and **Admins**, ensuring transparency, accountability, and efficient grievance management.

---

## Tech Stack

|      Frontend      |      Backend      |      Other Tools      |
|:-------------------|:------------------|:----------------------|
| <ul><li>Angular</li><li>TypeScript</li><li>HTML, SCSS</li></ul>|<ul><li>Spring Boot</li><li>Spring Security (JWT Authentication)</li><li>JPA / Hibernate</li><li>H2</li></ul>|<ul><li>Maven</li><li>Git & GitHub</li><li>Postman</li></ul>|

---

## Project Structure

CivicVision/<br>
├── backend/   (Spring Boot backend)<br>
├── frontend/  (Angular frontend)<br>
├── docker-compose.yml<br>
├── README.md<br>
├── .gitignore<br>


---

## Prerequisites

Check the following installed on the system:

- Java 17 or above
- Node.js (LTS recommended)
- Maven
- Git

---

## Backend Setup (Spring Boot)

### 1️⃣ Configure Database

The project uses an embedded H2 database by default, so no external database setup is required.
Data is persisted in `backend/data/civicvision.mv.db`.

Seeded admin login:
- Email: `admin@CivicVision.local`
- Password: `Admin@123`

### 2️⃣ Run Backend

Open a PowerShell terminal at the project root and run:
```powershell
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```
Backend will start at http://localhost:8080. Keep this terminal open.

Run tests separately when needed:
```powershell
.\mvnw.cmd clean test
```

Only run one backend instance at a time. The embedded H2 database is locked by the running instance; to restart it, press `Ctrl+C` in its terminal before starting it again. Do not delete the database files.

## Frontend Setup (Angular)

### 1️⃣ Install Dependencies

Open a second PowerShell terminal at the project root:
```bash
Set-Location .\frontend\civicvision-frontend
npm install
```
## 2️⃣ Configure API URL

Edit: frontend/civicvision-frontend/src/environments/environment.ts

```bash
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```
### 3️⃣ Run Frontend

```powershell
npm start
```
Frontend will be available at: http://localhost:4200

Run `npm start` (or `npx ng serve`) from `frontend\civicvision-frontend`, where the Angular workspace and local CLI are installed. Running `npx ng serve` from the parent `frontend` folder cannot find that CLI.

## Authentication & Roles

The application supports role-based access:

- **Citizen** – Register complaints, track status, submit feedback
- **Officer** – View assigned grievances, update status
- **Admin** – Manage users, assign officers, view reports

JWT-based authentication is implemented for secure access.

## Some API Endpoints

| Method | Endpoint                    | Description             |
| ------ | --------------------------- | ----------------------- |
| POST   | /api/auth/register          | User registration       |
| POST   | /api/auth/login             | User login              |
| POST   | /api/grievances             | Submit grievance        |
| GET    | /api/grievances             | View grievances         |
| PUT    | /api/grievances/{id}/status | Update grievance status |


## Key Features

- Secure authentication using JWT
- Role-based dashboards
- Grievance lifecycle tracking
- Officer assignment workflow
- Feedback system
- Clean, modular architecture

## Author

Poorvi Naveen\
poorvinaveen31@gmail.com\
Full Stack Developer\
Infosys Springboard Virtual Internship Intern\
CivicVision Project
