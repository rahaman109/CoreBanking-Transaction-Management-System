# Core Banking Transaction Management System

## Overview

The **Core Banking Transaction Management System** is a backend application developed using **Spring Boot and Microservices Architecture**. The main objective of this project is to manage banking operations such as customer management, authentication, account management, and financial transactions through independent and interconnected microservices.

The application follows a distributed microservices architecture, where each service is responsible for a specific business functionality. Spring Cloud Gateway is used as the single entry point for handling incoming API requests, while Spring Security provides authentication and role-based authorization.

The system is designed with a focus on security, modularity, data consistency, and maintainability.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application development |
| Spring Cloud Gateway | API Gateway and request routing |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| Spring Data JPA | Database operations |
| Hibernate | ORM and entity management |
| PostgreSQL | Relational database |
| Maven | Dependency management and build |
| REST APIs | Communication between services |
| Postman | API testing |
| Git & GitHub | Version control |

## Microservices Architecture

The application is divided into five independent microservices, each responsible for a particular business operation.

### 1. Customer Service
Responsible for managing customer-related information and operations.

**Responsibilities:**
- Customer registration and management.
- Store and retrieve customer information.
- Manage customer details.
- Provide customer-related APIs.

### 2. Authentication Service
Responsible for managing user authentication and access control.

**Responsibilities:**
- User registration.
- User login.
- Password authentication.
- JWT token generation.
- Role-based access management.

### 3. Account Service
Responsible for managing customer bank accounts.

**Responsibilities:**
- Account creation and management.
- Retrieve account information.
- Manage account details and status.
- Associate bank accounts with customers.

### 4. Transaction Service
Responsible for handling banking transactions.

**Responsibilities:**
- Deposit operations.
- Withdrawal operations.
- Fund transfers between accounts.
- Transaction history management.
- Transaction details retrieval.
- Account balance management.
- Transaction validation and exception handling.

### 5. API Gateway
Acts as the central entry point for all incoming client requests.

**Responsibilities:**
- Route requests to appropriate microservices.
- Integrate JWT-based authentication.
- Validate authentication tokens.
- Handle authorization.
- Forward authenticated user information to downstream services.

## Key Features

- Microservices-based backend architecture.
- JWT-based authentication and authorization.
- Role-based access control for Admin and Customer roles.
- Secure REST API endpoints.
- Customer registration and authentication.
- Bank account management.
- Deposit and withdrawal operations.
- Account-to-account fund transfers.
- Transaction history and transaction details.
- Input validation using Bean Validation.
- Centralized API request routing through Spring Cloud Gateway.
- Exception handling and meaningful HTTP response codes.
- Database persistence using Spring Data JPA and Hibernate.
- Transaction management to maintain data consistency during financial operations.

## Security Implementation

Security is an important part of this application.

The project uses **Spring Security and JWT** to secure REST APIs.

The authentication and authorization flow includes:

1. Users register through the Authentication Service.
2. Users log in using their credentials.
3. The Authentication Service validates credentials and generates a JWT token.
4. Clients include the JWT token in subsequent API requests.
5. The API Gateway validates the token.
6. User information and roles are forwarded to the appropriate downstream service.
7. Role-based authorization ensures that users can access only permitted operations.

## Project Architecture

```text
                   Client / Postman
                          |
                          |
                    API Gateway
                          |
          +---------------+---------------+
          |               |               |
          |               |               |
   Authentication     Customer        Account
      Service          Service         Service
          |
          |
     JWT Token
          
          |
     Transaction
       Service
          |
          |
      PostgreSQL
```

**Note:** All five services are independently maintained. The API Gateway acts as the central entry point and routes requests to the appropriate services.

## Database

PostgreSQL is used as the relational database.

Spring Data JPA and Hibernate are used for database interaction, entity mapping, and persistence operations.

The application maintains separate service-level data models according to business requirements.

## API Testing

All REST API endpoints were tested using Postman.

Testing includes:
- Customer registration and login.
- JWT authentication.
- Role-based access restrictions.
- Account creation and retrieval.
- Deposit and withdrawal operations.
- Fund transfers.
- Transaction history retrieval.
- Invalid request and exception scenarios.

## Project Structure

```text
Core-Banking-Transaction-Management-System/
│
├── api-gateway/
│
├── authentication-service/
│
├── customer-service/
│
├── account-service/
│
├── transaction-service/
│
└── README.md
```

## How to Run the Project

### Prerequisites

- Java 17 or above.
- Maven.
- PostgreSQL.
- Postman.
- IDE such as IntelliJ IDEA or Eclipse.

### Steps

1. Clone the repository:

```bash
git clone https://github.com/rahaman109/BankCore-Banking-Transaction-Management-System.git
```

2. Open the project in your preferred IDE.

3. Configure the PostgreSQL database connection in each service's `application.properties` file.

4. Configure the required service ports and internal service communication properties.

5. Start the microservices individually.

6. Start the API Gateway.

7. Use Postman to access and test the REST APIs through the API Gateway.

**Important:** Configure your own database credentials and required security properties before running the application. Do not commit passwords, JWT secrets, or internal service keys to GitHub.

## Learning Outcomes

Through this project, I gained practical experience in:

- Developing backend applications using Spring Boot.
- Implementing microservices architecture.
- Designing and developing RESTful APIs.
- Implementing JWT authentication using Spring Security.
- Managing role-based authorization.
- Working with Spring Cloud Gateway.
- Performing database operations using Spring Data JPA and Hibernate.
- Handling banking transactions and business validations.
- Managing communication between independent microservices.
- Testing REST APIs using Postman.

## Author

**Abdul Rahaman**

- GitHub: https://github.com/rahaman109
- LinkedIn: https://www.linkedin.com/in/abdulrahaman109

---

**Project:** Core Banking Transaction Management System

**Architecture:** Microservices

**Backend:** Java, Spring Boot

**Database:** PostgreSQL
