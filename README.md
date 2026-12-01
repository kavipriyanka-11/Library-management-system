# Library Management System

A secure and efficient Library Management System backend application developed using **Java and Spring Boot**. The application provides RESTful APIs for managing books, library members, authentication, and borrowing and returning transactions.

## Key Features

- **Book Management:** Perform CRUD operations to manage book records.
- **Member Management:** Manage library member information and accounts.
- **Authentication and Authorization:** Implement secure authentication using Spring Security and JWT.
- **Role-Based Access Control:** Provide separate access permissions for Admin and Member roles.
- **Book Search:** Search books using title and author filters.
- **Book Availability Tracking:** Monitor book availability and inventory updates.
- **Borrowing Management:** Manage book borrowing transactions.
- **Return Management:** Process book returns and update book availability.
- **Due Date Tracking:** Maintain a 14-day borrowing period.
- **API Documentation:** Document REST API endpoints using Swagger.

## Technologies Used

- **Programming Language:** Java
- **Backend Framework:** Spring Boot
- **Security:** Spring Security, JWT
- **ORM Framework:** Hibernate
- **Data Access:** Spring Data JPA
- **Database:** MySQL
- **Unit Testing:** JUnit, Mockito
- **API Testing:** Postman
- **API Documentation:** Swagger

## Application Architecture

The application follows a layered architecture to ensure separation of concerns, maintainability, and scalability.

``` text
Client / Postman
       |
       v
Controller Layer
       |
       v
Service Layer
       |
       v
Repository Layer
       |
       v
MySQL Database
```

**Security Layer:** Spring Security and JWT-based authentication.

## REST API Implementation

Implemented **10 REST API endpoints** to support the following operations:

- Book CRUD operations.
- Member management.
- User authentication.
- Book search by title and author.
- Borrowing and returning transactions.
- Inventory and availability updates.

## Security Implementation

- Integrated Spring Security for application security.
- Implemented JWT-based authentication.
- Configured role-based access control for Admin and Member roles.
- Secured restricted operations against unauthorized access.

## Database Management

Integrated **MySQL** using Spring Data JPA and Hibernate to manage:

- Book records and availability.
- Member information.
- Borrowing and returning transactions.
- Inventory updates.

## Testing and Documentation

- **JUnit:** Performed unit testing.
- **Mockito:** Mocked dependencies for service-layer testing.
- **Postman:** Validated REST API requests and responses.
- **Swagger:** Documented API endpoints.

## Installation and Setup

**Prerequisites**

- Java JDK
- MySQL
- Maven
- IntelliJ IDEA or Eclipse
- Postman

**Step 1: Clone the Repository**

``` bash
git clone https://github.com/YOUR_USERNAME/library-management-system.git
```

**Step 2: Create the Database**

``` sql
CREATE DATABASE library_management;
```

**Step 3: Configure Database Credentials**

Update the `application.properties` file.

``` properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_management
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Step 4: Run the Application**

Open the project in IntelliJ IDEA or Eclipse and run the main Spring Boot application class.

**Step 5: Test the APIs**

Use Postman to test the REST API endpoints and verify their responses.

## Learning Outcomes

- Developed RESTful APIs using Java and Spring Boot.
- Gained practical experience in CRUD operations.
- Implemented authentication and authorization using JWT.
- Integrated MySQL using Spring Data JPA and Hibernate.
- Performed unit testing using JUnit and Mockito.
- Tested and documented APIs using Postman and Swagger.

## Future Enhancements

- Implement fine management for overdue books.
- Add email notifications for due dates.
- Introduce advanced book filtering and sorting.
- Develop a frontend interface.
- Deploy the application to a cloud platform.

## Author

**Kavi Priyanka** 
**LinkedIn:** Kavi Priyanka →
(https://www.linkedin.com/in/kavi-priyanka11/)
