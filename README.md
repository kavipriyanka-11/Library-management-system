# 📚 Library Management System

A backend REST API built with **Java, Spring Boot and MySQL** to manage books, members and borrowing operations.
It is secured with **JWT authentication** and **role-based access control** (Admin / Member), tested with
**JUnit and Mockito**, and documented with **Swagger (OpenAPI)**.

---

## ✨ Features

- **JWT authentication** – register and login to receive a Bearer token (stateless, no sessions)
- **Role-based access control** – `ADMIN` manages books and views members, `MEMBER` borrows and returns books
- **10 REST API endpoints** covering authentication, book CRUD, search, members, borrowing and returning
- **Book search** by title and/or author (case-insensitive, partial match) with **pagination**
- **Inventory tracking** – available copies decrease on borrow and increase on return
- **14-day due date** automatically set when a book is borrowed
- **Validation and error handling** – clean JSON error responses via a global exception handler
- **Unit tests** with JUnit 5 and Mockito for the borrow/return and book logic
- **Swagger UI** for interactive API documentation

---

## 🛠️ Tech Stack

| Layer          | Technology                                         |
|----------------|----------------------------------------------------|
| Language       | Java 17                                            |
| Framework      | Spring Boot 3.3                                    |
| Security       | Spring Security, JWT (jjwt)                        |
| Persistence    | Spring Data JPA, Hibernate, MySQL                  |
| Testing        | JUnit 5, Mockito                                   |
| API Docs       | Swagger / springdoc-openapi                        |
| Build Tool     | Maven                                              |

---

## 📁 Project Structure

```
library-management-system
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/kavipriyanka/library
    │   │   ├── LibraryManagementApplication.java
    │   │   ├── config        # SecurityConfig, OpenApiConfig, DataInitializer
    │   │   ├── controller    # Auth, Book, Member, Borrow controllers
    │   │   ├── dto           # Request / response records
    │   │   ├── entity        # User, Book, BorrowRecord, Role
    │   │   ├── exception     # Custom exceptions + GlobalExceptionHandler
    │   │   ├── repository    # Spring Data JPA repositories
    │   │   ├── security      # JwtService, JwtAuthenticationFilter, UserDetailsService
    │   │   └── service       # Business logic
    │   └── resources/application.properties
    └── test/java/com/kavipriyanka/library/service
        ├── BookServiceTest.java
        └── BorrowServiceTest.java
```

---

## 🔌 API Endpoints (10)

| #  | Method   | Endpoint                 | Access   | Description                                   |
|----|----------|--------------------------|----------|-----------------------------------------------|
| 1  | `POST`   | `/api/auth/register`     | Public   | Register a new member and get a JWT           |
| 2  | `POST`   | `/api/auth/login`        | Public   | Login and get a JWT                           |
| 3  | `POST`   | `/api/books`             | ADMIN    | Add a new book                                |
| 4  | `GET`    | `/api/books`             | Any user | Search by `title` / `author` with pagination  |
| 5  | `GET`    | `/api/books/{id}`        | Any user | Get a book by id                              |
| 6  | `PUT`    | `/api/books/{id}`        | ADMIN    | Update a book                                 |
| 7  | `DELETE` | `/api/books/{id}`        | ADMIN    | Delete a book (only if it has no history)     |
| 8  | `GET`    | `/api/members`           | ADMIN    | List members (paginated)                      |
| 9  | `POST`   | `/api/borrow/{bookId}`   | MEMBER   | Borrow a book (due in 14 days)                |
| 10 | `POST`   | `/api/return/{recordId}` | MEMBER   | Return a borrowed book                        |

Search example: `GET /api/books?title=java&author=bloch&page=0&size=5`

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+ (or use your IDE)
- MySQL 8+ running locally

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/library-management-system.git
cd library-management-system
```

### 2. Configure the database

The database `library_db` is created automatically. Set your MySQL credentials with environment variables
(defaults are `root` / `root`):

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
```

Optional settings: `DB_URL`, `JWT_SECRET` (Base64, at least 256 bits), `JWT_EXPIRATION_MS`,
`ADMIN_EMAIL`, `ADMIN_PASSWORD`. You can also edit `src/main/resources/application.properties`.

> ⚠️ Change `JWT_SECRET` and the admin password before deploying anywhere public.

### 3. Run the application

```bash
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

### 4. Open Swagger UI

**http://localhost:8080/swagger-ui.html**

Click **Authorize**, paste your JWT token (without the `Bearer ` prefix) and try the endpoints.

---

## 🔐 Default Accounts

On first start the app creates:

| Role   | Email               | Password    |
|--------|---------------------|-------------|
| ADMIN  | `admin@library.com` | `Admin@123` |

Four sample books are also added. New users who call `/api/auth/register` are always created as **MEMBER**.

---

## 🧪 Try It With cURL

**Login as admin**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@library.com","password":"Admin@123"}'
```

**Add a book (admin token)**
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Refactoring","author":"Martin Fowler","isbn":"9780134757599","totalCopies":3}'
```

**Register a member and borrow a book**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Priya","email":"priya@example.com","password":"secret123"}'

curl -X POST http://localhost:8080/api/borrow/1 \
  -H "Authorization: Bearer <MEMBER_TOKEN>"
```

**Return the book** (use the `recordId` from the borrow response)
```bash
curl -X POST http://localhost:8080/api/return/1 \
  -H "Authorization: Bearer <MEMBER_TOKEN>"
```

A borrow response looks like:

```json
{
  "recordId": 1,
  "bookId": 1,
  "bookTitle": "Clean Code",
  "memberEmail": "priya@example.com",
  "borrowDate": "2026-12-01",
  "dueDate": "2026-12-15",
  "returnDate": null
}
```

---

## ✅ Running the Tests

```bash
mvn test
```

The unit tests (JUnit 5 + Mockito) cover:

- Borrowing: success, due date set to 14 days, no copies available, already borrowed, book not found
- Returning: success, already returned, returned by a different member, record not found
- Books: add, duplicate ISBN, search with filters and pagination, update with consistent copies, delete rules

---

## 🔒 Security Overview

1. User logs in → server returns a signed **JWT** (HS256).
2. Client sends `Authorization: Bearer <token>` on every request.
3. `JwtAuthenticationFilter` validates the token and loads the user.
4. `SecurityConfig` enforces roles per endpoint (`ADMIN` / `MEMBER`).
5. Passwords are stored hashed with **BCrypt**.

---

## 🔮 Future Improvements

- Fine / overdue tracking and email reminders
- "My borrowed books" and overdue-books endpoints
- Optimistic locking for concurrent borrowing of the last copy
- Integration tests with Testcontainers
- Docker Compose setup for the app and MySQL

---

## 👩‍💻 Author

**Kavi Priyanka**
📧 kavipriyanka471@gmail.com
🔗 [LinkedIn](https://www.linkedin.com/in/kavi-priyanka11)
