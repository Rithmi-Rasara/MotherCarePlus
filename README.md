# MotherCarePlus - Web Application

A comprehensive digital maternal and child healthcare management platform.

## Project Structure

```
MotherCarePlus/
├── mothercare-web/             # Frontend Web Application (React + Vite)
├── MotherCareAPI-SpringBoot/   # Backend REST API (Java Spring Boot)
├── mothercare_db.sql           # MySQL Database Schema & Seed Data
├── ER Final.jpeg               # Entity-Relationship Diagram
└── UseCase.png                 # Use Case Diagram
```

## Getting Started

### 1. Database Setup
- Start MySQL server (e.g., via XAMPP or local MySQL).
- Import `mothercare_db.sql` into MySQL:
  ```bash
  mysql -u root -p mothercare_db < mothercare_db.sql
  ```

### 2. Backend (Spring Boot)
- Open `MotherCareAPI-SpringBoot` in your IDE (IntelliJ IDEA / VS Code) or terminal:
  ```bash
  cd MotherCareAPI-SpringBoot
  mvn spring-boot:run
  ```
- The backend runs on `http://localhost:8080`.

### 3. Frontend (React + Vite)
- Navigate to the frontend directory:
  ```bash
  cd mothercare-web
  npm install
  npm run dev
  ```
- The web app runs on `http://localhost:5173`.
