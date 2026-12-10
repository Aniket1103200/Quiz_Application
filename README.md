# Quiz Management Platform – Spring Boot REST API

A backend for online quizzes. Questions are grouped into quizzes by topic, users submit answers, and the system **scores and grades** them automatically and keeps a result history.

Built by a team of two: I built the core (data model, DTOs, DAO layer, exception handling, API response wrapper, controllers, User and Question services). My teammate wrote the Quiz and Result services.

## Features
- **Users:** register, update profile and log in. Passwords are stored only as **BCrypt hashes** and login compares with `PasswordEncoder.matches`. Registration checks password strength and rejects duplicate emails. Each user has a role (`STUDENT` or `TEACHER`).
- **Questions:** create questions and fetch a **random set of questions for a topic**
- **Quizzes:** generate a quiz for a topic from a random set of questions, and list quizzes by topic
- **Results:** submit answers and get an automatic score, percentage and grade (**A, B, C, D or FAIL**)
- **Analytics:** results per user, results per quiz, **top 5 students per quiz** and a list of students who failed

## Architecture
```
controller  →  service (interface + implementation)  →  dao (Spring Data JPA)  →  MySQL
     ↑                       ↑
  DTOs (request/response, ModelMapper)    entities (User, Quiz, Question, Result)
```
- **Layered design:** Controller, Service and DAO layers, with separate request and response DTOs
- **Validation:** Bean Validation plus a **custom annotation** (`@ValidOptions`) that checks question options
- **Error handling:** a global `@RestControllerAdvice` exception handler and custom exceptions (`ResourceNotFoundException`, `QuizApplicationException`)
- **Consistent API responses:** an `ApiResponse` wrapper built with the builder pattern
- **Git workflow:** each layer was built on its own feature branch (model, DTOs, DAO, exception handling, controller, services) and merged through pull requests

## REST Endpoints (overview)

| Resource | Method & Path | Purpose |
|---|---|---|
| User | `POST /user` | Register a user |
| User | `PUT /user/{id}` | Update a user |
| User | `POST /user/login` | Log in |
| Question | `POST /question` | Create a question |
| Question | `GET /question/{id}` | Get one question |
| Question | `GET /question/fetch_set_of_questions?topic=…&noOfQuestions=…` | Get a random question set for a topic |
| Quiz | `POST /quiz?topic=…&noOfQuestion=…` | Generate a quiz for a topic |
| Quiz | `GET /quiz/{id}` | Get one quiz |
| Quiz | `GET /quiz/list_of_quiz?topic=…` | List quizzes for a topic |
| Result | `POST /result` | Submit answers → score and grade |
| Result | `GET /result/{id}` | Get one result |
| Result | `GET /result/list_of_result/user/{uId}` | Results of one user |
| Result | `GET /result/list_of_result/quiz/{qId}` | Results of one quiz |
| Result | `GET /result/list_of_result/user/top5/{qId}` | Top 5 students of a quiz |
| Result | `GET /result/list_of_result/user/fail/{qId}` | Students who failed a quiz |

## Tech Stack
Java 17 · Spring Boot 3 · Spring Web · Spring Data JPA (Hibernate) · Spring Security (BCrypt) · Bean Validation · ModelMapper · Lombok · MySQL · Maven · JUnit 5 / Mockito

## Tests
Unit tests for registration and login run without a database:
```bash
cd backend
./mvnw test -Dtest=UserServiceTest
```
They check that passwords are saved as hashes, duplicate emails are rejected, login works with the hashed password, and the password rule accepts strong and rejects weak passwords.

## Current limitations
- Login checks email and password but does **not issue a token** (no JWT/session yet), so the other endpoints are not protected and roles are not enforced. That is the next step.
- The `contextLoads` test starts the full app and needs a running MySQL database.

## Run locally
1. Create a MySQL database and add the connection settings to `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/quiz_db
   spring.datasource.username=<your-user>
   spring.datasource.password=<your-password>
   spring.jpa.hibernate.ddl-auto=update
   ```
2. Start the app:
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
3. The API runs on `http://localhost:8080`.
