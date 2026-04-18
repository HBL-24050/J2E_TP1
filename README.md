# TP1 — Spring Boot REST API

A RESTful API for student and course management built with Spring Boot, JPA/Hibernate, and MySQL.

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA / Hibernate
- Spring Validation
- MySQL

## Prerequisites

- JDK 17+
- MySQL running locally
- A database named `j2e_tp1` accessible by user `study` / `password123`

```sql
CREATE DATABASE j2e_tp1;
CREATE USER 'study'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON j2e_tp1.* TO 'study'@'localhost';
FLUSH PRIVILEGES;
```

## Running the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

Tables are created/updated automatically via `spring.jpa.hibernate.ddl-auto=update`.

---

## API Reference

### Students

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/students` | List all students |
| `GET` | `/api/students?page=0&size=10` | Paginated list |
| `GET` | `/api/students?name=alice` | Search by name |
| `GET` | `/api/students/{id}` | Get student by ID |
| `POST` | `/api/students` | Create a new student |
| `PUT` | `/api/students/{id}` | Update a student |
| `DELETE` | `/api/students/{id}` | Delete a student |

**Student payload:**
```json
{
  "name": "Alice Dupont",
  "email": "alice@example.com"
}
```

**Student response (DTO):**
```json
{
  "id": 1,
  "name": "Alice Dupont",
  "email": "alice@example.com",
  "courseCount": 2
}
```

---

### Courses

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/courses` | List all courses |
| `GET` | `/api/courses/{id}` | Get course by ID |
| `POST` | `/api/courses` | Create a new course |
| `PUT` | `/api/courses/{id}` | Update a course |
| `DELETE` | `/api/courses/{id}` | Delete a course |

**Course payload:**
```json
{
  "title": "Java EE"
}
```

---

### Inscriptions (Bonus — Many-to-Many)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/students/{sid}/courses` | List courses for a student |
| `POST` | `/api/students/{sid}/courses/{cid}` | Enroll student in course |
| `DELETE` | `/api/students/{sid}/courses/{cid}` | Unenroll student from course |

---

## Error Handling

All errors return a consistent JSON response:

```json
{
  "status": 404,
  "message": "Student not found with id: 99",
  "timestamp": "2026-04-18T07:45:00"
}
```

Validation errors (400) also include a field-level `errors` map:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-04-18T07:45:00",
  "errors": {
    "email": "Email must be valid",
    "name": "Name is required"
  }
}
```

---

## Project Structure

```
src/main/java/com/j2e/tp1/
├── Tp1Application.java
├── controller/
│   ├── StudentController.java
│   ├── CourseController.java
│   └── InscriptionController.java
├── dto/
│   └── StudentDTO.java
├── entity/
│   ├── Student.java
│   └── Course.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
└── repository/
    ├── StudentRepository.java
    └── CourseRepository.java
```
