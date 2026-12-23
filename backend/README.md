# TaskFlow Backend (Spring Boot 3 + MySQL)

Complete REST API backend for the existing TaskFlow React frontend, built with **Java 17, Spring Boot 3.3.5, Spring Data JPA, Spring Security (JWT + BCrypt), and MySQL**.

## 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+
- Node.js 18+ (for the React frontend)

## 2. Database Setup
Run the schema script in MySQL (or let Hibernate auto-create the tables on startup):
```bash
mysql -u root -p < src/main/resources/schema.sql
```
Configure database credentials via environment variables or edit `src/main/resources/application.properties`:
- `DB_HOST` (default: `localhost`)
- `DB_PORT` (default: `3306`)
- `DB_NAME` (default: `taskflow_db`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (default: `root`)
- `JWT_SECRET` (required; provide a unique secret of at least 32 bytes)
- `CORS_ALLOWED_ORIGINS` (default: `http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000`)

## 3. Running Backend & Frontend

### Start Backend
```bash
cd backend
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`.

### Start Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.

## 4. API Endpoints

### Authentication
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Authenticate and receive JWT |
| POST | `/api/auth/logout` | Public | Logout endpoint |

### User Profile
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/users/me` | Bearer JWT | Get current user profile |
| PUT | `/api/users/me` | Bearer JWT | Update name / accountType |

### Tasks
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/tasks` | Bearer JWT | List tasks (`search`, `status`, `priority`, `category`, `sortBy`) |
| GET | `/api/tasks/{id}` | Bearer JWT | Get single task details |
| POST | `/api/tasks` | Bearer JWT | Create a new task |
| PUT | `/api/tasks/{id}` | Bearer JWT | Update an existing task |
| PATCH | `/api/tasks/{id}/status` | Bearer JWT | Update only task status |
| DELETE | `/api/tasks/{id}` | Bearer JWT | Delete a task |
| GET | `/api/tasks/today` | Bearer JWT | Tasks due today |
| GET | `/api/tasks/upcoming` | Bearer JWT | Upcoming incomplete tasks |
| GET | `/api/tasks/calendar` | Bearer JWT | Tasks in date range (`startDate`, `endDate`) |

### Dashboard
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/dashboard/stats` | Bearer JWT | Dynamic stats & completion percentage |

## 5. Sample Requests & Responses

### Register (`POST /api/auth/register`)
Request:
```json
{
  "name": "Gowtham",
  "email": "gowtham@example.com",
  "password": "password123"
}
```
Response (`201 Created`):
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "name": "Gowtham",
    "email": "gowtham@example.com",
    "role": "USER",
    "accountType": "Student account",
    "createdAt": "2026-12-23T10:45:00",
    "updatedAt": "2026-12-23T10:45:00"
  }
}
```

### Create Task (`POST /api/tasks`)
Header: `Authorization: Bearer <token>`
Request:
```json
{
  "title": "Complete Data Structures assignment",
  "subject": "Computer Science",
  "dueDate": "2026-12-25",
  "priority": "High",
  "category": "Study",
  "status": "Pending"
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Complete Data Structures assignment",
  "subject": "Computer Science",
  "dueDate": "2026-12-25",
  "priority": "High",
  "category": "Study",
  "status": "Pending",
  "createdAt": "2026-12-23T10:46:00",
  "updatedAt": "2026-12-23T10:46:00",
  "userId": 1
}
```

### Dashboard Stats (`GET /api/dashboard/stats`)
Response (`200 OK`):
```json
{
  "totalTasks": 4,
  "completedTasks": 1,
  "pendingTasks": 2,
  "inProgressTasks": 1,
  "upcomingTasks": 2,
  "overdueTasks": 0,
  "dueTodayTasks": 1,
  "completionPercentage": 25.0
}
```
