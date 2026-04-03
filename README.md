# Zorvyn Fintech - Finance Dashboard Backend

This is the backend architecture for the Zorvyn Finance Dashboard. Instead of a monolith, I built this as a set of independent microservices to cleanly handle financial data processing, strict role-based access control (RBAC), and fast dashboard aggregations.

## Architecture Overview

Going with a microservice architecture here was a deliberate choice to keep concerns separated and make the system easier to scale. Here is how the network is broken down:

* **API Gateway (Port 8080):** The single point of entry. It handles global CORS configuration and acts as a reverse proxy, intelligently routing frontend traffic so internal ports are never exposed.

* **IAM Service (Port 8081):** Identity and Access Management. Issues stateless JWTs, handles user authentication, and enforces security rules (like locking out suspended accounts).

* **Finance Service (Port 8082):** The core transactional engine. Manages all CRUD operations for financial records, handles input validation, and manages secure soft-deletes.

* **Dashboard Service (Port 8083):** The read-only analytics engine. Instead of pulling data into memory and looping through it in Java, this service pushes the heavy lifting down to the database using optimized JPQL aggregations.

* **Shared Core Library:** A custom local Maven dependency. I built this to share standardized API responses and a Global Exception Handler across the ecosystem, keeping the API contracts uniform and avoiding duplicate code.

## Project Structure

    zorvyn-assignment/
    ├── shared-core/                     # Common DTOs, ApiResponse, GlobalExceptionHandler
    │   ├── src/main/java/com/zorvyn/shared_core/
    │   └── pom.xml
    ├── iam-service/                     # Port 8081 (Auth, JWT, RBAC)
    │   ├── src/main/java/com/zorvyn/iam_service/
    │   │   ├── config/                  # Security config, Swagger config
    │   │   ├── controller/              # Auth endpoints
    │   │   ├── dto/                     # Request/Response DTOs
    │   │   ├── entity/                  # User entity, Role enum
    │   │   ├── repository/              # User JPA repository
    │   │   ├── security/               # JWT filter, token utilities
    │   │   └── service/                 # Auth business logic
    │   └── pom.xml
    ├── finance-service/                 # Port 8082 (Transactions, Soft-Delete, Pagination)
    │   ├── src/main/java/com/zorvyn/finance_service/
    │   │   ├── config/                  # Security config, Swagger config
    │   │   ├── controller/              # Record CRUD endpoints
    │   │   ├── dto/                     # Request/Response DTOs
    │   │   ├── entity/                  # FinancialRecord entity, TransactionType enum
    │   │   ├── repository/              # Record JPA repository
    │   │   ├── security/               # JWT filter, token utilities
    │   │   └── service/                 # Record business logic
    │   └── pom.xml
    ├── dashboard-service/               # Port 8083 (Aggregations, Monthly Trends)
    │   ├── src/main/java/com/zorvyn/dashboard_service/
    │   │   ├── config/                  # Security config, Swagger config
    │   │   ├── controller/              # Dashboard summary endpoint
    │   │   ├── dto/                     # CategoryTotal, MonthlyTrend, Summary DTOs
    │   │   ├── entity/                  # FinancialRecordView (read-only entity)
    │   │   ├── repository/              # JPQL aggregation queries
    │   │   ├── security/               # JWT filter, token utilities
    │   │   └── service/                 # Dashboard aggregation logic
    │   └── pom.xml
    ├── api-gateway/                     # Port 8080 (Routing, Rate Limiting, CORS)
    │   ├── src/main/java/com/zorvyn/api_gateway/
    │   │   └── config/                  # Gateway routes, CORS, Bucket4j rate limiting
    │   └── pom.xml
    └── README.md

## Tech Stack & Production-Ready Features

* **Language & Framework:** Java 17 + Spring Boot 3.2.3.

* **Database:** MySQL. Because we are dealing with financial tracking and mathematical aggregations, a relational database is strictly superior here compared to a NoSQL document store.

* **Authentication:** Stateless JWTs with a Zero-Trust setup. The IAM service mints the token, and every other microservice independently verifies its signature using custom security filters.

* **Rate Limiting:** Implemented Bucket4j to protect core endpoints from spam and brute-force attacks, limiting traffic to a sustainable threshold per IP.

* **Advanced Pagination & Filtering:** The API handles massive datasets safely by returning Spring Data Page objects, allowing the frontend to dynamically filter by date, category, and type without crashing the server.

* **Global Error Handling:** A centralized @RestControllerAdvice guarantees that no matter what fails (validation, security, or runtime logic), the frontend always receives a clean, standardized JSON error instead of a stack trace.

* **Unit Testing:** Implemented isolated unit testing using JUnit 5 and Mockito to mock database dependencies and verify core business logic without mutating actual data.

## Role-Based Access Control (RBAC) & Security Strategy

Because financial data is highly sensitive, I implemented a strict, multi-tiered authorization matrix using Spring Security's @PreAuthorize method-level decorators. The system enforces the principle of least privilege across three distinct roles:

**ADMIN:** Granted full management access. Only Admins can execute POST, PUT, and DELETE requests to mutate the financial ledger.

> Reasoning: System administrators and lead accountants need full control to correct data entry errors and manage the overall dataset securely.

**ANALYST:** Granted deep read-only access. Analysts can hit GET /records to view and filter paginated transaction rows, and GET /summary for aggregations. They receive a 403 Forbidden if they attempt to modify data.

> Reasoning: Financial analysts need granular access to raw data to run reports and audits, but they should never be able to alter the financial truth of the ledger.

**VIEWER:** Granted high-level read-only access. Viewers are restricted entirely to the GET /dashboard/summary endpoint. They cannot view individual transaction rows.

> Reasoning: Designed for executives or external stakeholders who only need the "big picture" (totals, trends, net balance) without exposing sensitive, line-item financial transactions.

## Setup Instructions

### Prerequisites

* JDK 17+
* Maven 3.8+
* MySQL 8.0+ running on localhost:3306

### Step 1: Clone the Repository

    git clone https://github.com/your-username/zorvyn-fintech-backend.git
    cd zorvyn-fintech-backend

### Step 2: Database Configuration

Create the database in your MySQL instance:

    CREATE DATABASE zorvyn_db;

Note: The application uses Hibernate ddl-auto: update, so all tables will be created automatically on first startup. No manual schema setup required.

### Step 3: Install the Shared Core Library

This project uses a custom shared library for standardized API responses and global exception handling. You must install this to your local .m2 repository first:

    cd shared-core
    mvn clean install
    cd ..

### Step 4: Start the Microservices

Open four separate terminal tabs and run each service in order:

Terminal 1 - IAM Service (Port 8081):

    cd iam-service
    mvn clean spring-boot:run

Terminal 2 - Finance Service (Port 8082):

    cd finance-service
    mvn clean spring-boot:run

Terminal 3 - Dashboard Service (Port 8083):

    cd dashboard-service
    mvn clean spring-boot:run

Terminal 4 - API Gateway (Port 8080):

    cd api-gateway
    mvn clean spring-boot:run

### Step 5: Verify All Services Are Running

Once all four services are up, verify by hitting the health check:

    API Gateway:       http://localhost:8080
    IAM Service:       http://localhost:8081/swagger-ui.html
    Finance Service:   http://localhost:8082/swagger-ui.html
    Dashboard Service: http://localhost:8083/swagger-ui.html

The backend is now fully operational. Point your frontend or Postman directly at the API Gateway: http://localhost:8080.

## API Specifications & Validation Matrix

Every response (success or error) across all microservices is wrapped in a consistent ApiResponse envelope containing success, message, data, and timestamp.

### 1. IAM Service (/api/v1/auth)

**POST /register** - Registers a new user.

Input (Request Body):

    {
      "email": "arijit.kumar@zorvyn.io",
      "password": "SecurePassword123",
      "role": "ADMIN"
    }

Output (200 OK):

    {
      "success": true,
      "message": "User registered successfully",
      "data": "eyJhbGciOiJIUzI1NiJ9.eyJzdWI...",
      "timestamp": "2026-04-03T16:00:00.000Z"
    }

Error Output - Invalid Email Format (400 Bad Request):

    {
      "success": false,
      "message": "Input validation failed",
      "data": { "email": "must be a well-formed email address" },
      "timestamp": "2026-04-03T16:00:01.000Z"
    }

**POST /login** - Verifies credentials and hands back a signed Bearer token.

Input (Request Body):

    {
      "email": "arijit.kumar@zorvyn.io",
      "password": "SecurePassword123"
    }

Output (200 OK):

    {
      "success": true,
      "message": "Login successful",
      "data": "eyJhbGciOiJIUzI1NiJ9.eyJzdWI...",
      "timestamp": "2026-04-03T16:05:00.000Z"
    }

Error Output - Inactive Account or Bad Password (403 Forbidden):

    {
      "success": false,
      "message": "Access Denied: Account inactive or invalid credentials",
      "data": null,
      "timestamp": "2026-04-03T16:05:05.000Z"
    }

**PUT /{id}/status** - Toggles a user's account status (active/inactive). (Requires ADMIN token).

Input (Request Body):

    {
      "isActive": false
    }

Output (200 OK):

    {
      "success": true,
      "message": "User status updated successfully",
      "data": {
        "id": "f9e8d7c6-b5a4-3210-fedc-ba0987654321",
        "email": "arijit.kumar@zorvyn.io",
        "role": "ANALYST",
        "isActive": false
      },
      "timestamp": "2026-04-03T16:50:00.000Z"
    }

Error Output - Non-Admin Token Used (403 Forbidden):

    {
      "success": false,
      "message": "You do not have permission to perform this action",
      "data": null,
      "timestamp": "2026-04-03T16:50:05.000Z"
    }

### 2. Finance Service (/api/v1/records)

**POST /records** - Logs a new financial transaction. (Requires ADMIN token).

Input (Request Body):

    {
      "amount": 85000.00,
      "type": "INCOME",
      "category": "Salary",
      "date": "2026-04-01",
      "description": "Monthly compensation"
    }

Output (200 OK):

    {
      "success": true,
      "message": "Record created successfully",
      "data": {
        "id": "a1b2c3d4-e5f6-7a8b-9c0d-1234567890ab",
        "userId": "f9e8d7c6-b5a4-3210-fedc-ba0987654321",
        "amount": 85000.00,
        "type": "INCOME",
        "category": "Salary",
        "date": "2026-04-01",
        "description": "Monthly compensation",
        "deleted": false
      },
      "timestamp": "2026-04-03T16:10:00.000Z"
    }

Error Output - Negative Amount Constraint Failed (400 Bad Request):

    {
      "success": false,
      "message": "Input validation failed",
      "data": { "amount": "Amount must be positive" },
      "timestamp": "2026-04-03T16:10:05.000Z"
    }

**PUT /records/{id}** - Updates an existing financial record. (Requires ADMIN token).

Input (Request Body):

    {
      "amount": 90000.00,
      "type": "INCOME",
      "category": "Salary",
      "date": "2026-04-01",
      "description": "Updated compensation after bonus"
    }

Output (200 OK):

    {
      "success": true,
      "message": "Record updated successfully",
      "data": {
        "id": "a1b2c3d4-e5f6-7a8b-9c0d-1234567890ab",
        "userId": "f9e8d7c6-b5a4-3210-fedc-ba0987654321",
        "amount": 90000.00,
        "type": "INCOME",
        "category": "Salary",
        "date": "2026-04-01",
        "description": "Updated compensation after bonus",
        "deleted": false
      },
      "timestamp": "2026-04-03T16:12:00.000Z"
    }

Error Output - Record ID Not Found (404 Not Found / 400 Bad Request):

    {
      "success": false,
      "message": "Record not found",
      "data": null,
      "timestamp": "2026-04-03T16:12:05.000Z"
    }

**GET /records** - Retrieves active records with advanced filtering and pagination. (Requires ADMIN or ANALYST token).

Input: No JSON body required. Uses Query Parameters.

    ?page=0&size=5&type=EXPENSE&category=Software&date=2026-04-03

Output (200 OK):

    {
      "success": true,
      "message": "Records retrieved",
      "data": {
        "content": [
          {
            "id": "5700af6f-693c-45e6-84ff-af79e41c7cd2",
            "amount": 150.00,
            "type": "EXPENSE",
            "category": "Software",
            "date": "2026-04-03",
            "description": "AWS Bill",
            "deleted": false
          }
        ],
        "pageable": {
          "pageNumber": 0,
          "pageSize": 5
        },
        "totalElements": 42,
        "totalPages": 9,
        "last": false,
        "first": true
      },
      "timestamp": "2026-04-03T16:45:00.000Z"
    }

Error Output - VIEWER Attempting Access (403 Forbidden):

    {
      "success": false,
      "message": "You do not have permission to perform this action",
      "data": null,
      "timestamp": "2026-04-03T16:45:05.000Z"
    }

**DELETE /records/{id}** - Performs a secure soft-delete. (Requires ADMIN token).

Input: No JSON body required. ID is passed in the URL path.

Output (200 OK):

    {
      "success": true,
      "message": "Record deleted securely",
      "data": null,
      "timestamp": "2026-04-03T16:20:00.000Z"
    }

### 3. Dashboard Service (/api/v1/dashboard)

**GET /summary** - Calculates total income, expenses, category groupings, recent activity, and time-series monthly trends. (Requires ADMIN, ANALYST, or VIEWER token).

Input: No JSON body required. Uses Bearer Token in Header.

Output (200 OK):

    {
      "success": true,
      "message": "Dashboard summary generated successfully",
      "data": {
        "totalIncome": 85000.00,
        "totalExpenses": 1350.00,
        "netBalance": 83650.00,
        "expenseByCategory": [
          {
            "category": "Rent",
            "totalAmount": 1200.00
          },
          {
            "category": "Software",
            "totalAmount": 150.00
          }
        ],
        "recentActivity": [
          {
            "id": "5700af6f-693c-45e6-84ff-af79e41c7cd2",
            "amount": 150.00,
            "type": "EXPENSE",
            "category": "Software",
            "date": "2026-04-03",
            "description": "AWS Bill",
            "deleted": false
          }
        ],
        "monthlyTrends": [
          {
            "month": 4,
            "year": 2026,
            "totalIncome": 85000.00,
            "totalExpenses": 1350.00
          }
        ]
      },
      "timestamp": "2026-04-03T16:25:00.000Z"
    }

Error Output - Missing JWT / Unauthenticated User (401 Unauthorized):

    {
      "success": false,
      "message": "Full authentication is required to access this resource",
      "data": null,
      "timestamp": "2026-04-03T16:25:05.000Z"
    }

## The Soft-Delete Lifecycle

To keep financial audit trails intact, records are never actually dropped from the database. Instead, I implemented a soft-delete flow that updates the dashboard in real-time.

1. **Execute Soft Delete** (DELETE /api/v1/records/{id}): Using an ADMIN token, delete an expense. The database row is not dropped; instead, Hibernate's @SQLDelete intercepts the command and flips the deleted boolean to true.

2. **Verify Finance State** (GET /api/v1/records): The @Where(clause = "deleted = false") annotation ensures the deleted record is filtered out of the paginated response.

3. **Verify Dashboard State** (GET /api/v1/dashboard/summary): The database aggregations dynamically ignore the soft-deleted row. The net balance instantly updates without any application-level recalculation loops.

## Interactive API Documentation (Swagger)

I've wired up OpenAPI (Swagger) for every microservice. The UI includes JWT authorization support and pre-filled schemas so you can test the endpoints directly from the browser.

With the services running, view the docs here:

* IAM Service: http://localhost:8081/swagger-ui.html
* Finance Service: http://localhost:8082/swagger-ui.html
* Dashboard Service: http://localhost:8083/swagger-ui.html

**Author: Arijit Ajay Kumar**
