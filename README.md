# Employee Payroll Service — Spring Boot REST API

A modular, layered backend REST API built with **Java 21**, **Spring Boot 4.1.2**, **Spring Web MVC**, and **Spring Data JPA**. The application implements a clean separation of concerns across **Controller**, **Service**, **DTO**, and **Model** layers, exposing full CRUD endpoints for managing employee payroll records and backed by a comprehensive **JUnit 5 + MockMvc** automated test suite.

> **Branching Strategy (GitFlow):** This repository follows GitFlow. The `main` branch hosts production documentation and repository metadata, while the complete application source code and test suites reside on the `develop` branch and are integrated from feature branches via pull requests.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Problem Statement](#2-problem-statement)
3. [Key Features](#3-key-features)
4. [Tech Stack](#4-tech-stack)
5. [Detailed System Architecture](#5-detailed-system-architecture)
6. [Use Case Evolution Roadmap](#6-use-case-evolution-roadmap)
7. [Complete Directory Structure](#7-complete-directory-structure)
8. [Test Folders, Packages & Complete File-by-File Test Suite Inventory](#8-test-folders-packages--complete-file-by-file-test-suite-inventory)
9. [REST API Documentation](#9-rest-api-documentation)
10. [Prerequisites & Setup Instructions](#10-prerequisites--setup-instructions)
11. [Execution Steps](#11-execution-steps)
12. [Testing Instructions](#12-testing-instructions)
13. [Author](#13-author)

---

## 1. Project Overview

Managing employee compensation records across manual spreadsheets or ad-hoc scripts introduces calculation drift, data duplication, inconsistent formats, and poor maintainability.

**Employee Payroll Service** provides a centralized, lightweight Spring Boot RESTful web service enabling HR and payroll clients to create, list, fetch, update, and delete employee payroll entries over HTTP/JSON. Built incrementally across structured Use Cases (Section 1 and Section 2), the codebase progresses from Spring Boot project initialization and basic REST mapping to a decoupled, testable layered architecture:

- **API Contract Isolation (`dto`):** `EmployeePayrollDTO` encapsulates incoming JSON request payloads (`name`, `salary`) without exposing internal models directly.
- **Domain Representation (`model`):** `EmployeePayrollModel` represents employee compensation records within the application core.
- **Centralized Business Logic (`service`):** `EmployeePayrollService` manages in-memory `ArrayList<EmployeePayrollModel>` CRUD operations with 1-based positional indexing and safe boundary guards.
- **HTTP Transport Layer (`controller`):** `EmployeePayrollController` maps REST endpoints under `/employeepayrollservice` and translates service results into semantic HTTP status codes (`200 OK`, `201 Created`, `404 Not Found`).

---

## 2. Problem Statement

Tightly coupled web backends commonly suffer from three architectural shortcomings:

1. **Controller Bloat & Business-Logic Coupling:** Embedding collection management, index validation, and object transformation directly inside `@RestController` classes makes endpoints hard to test and evolve.
2. **Direct Internal Model Exposure:** Binding incoming HTTP payloads directly to persistence or domain classes tightly couples external API consumers to internal schema changes.
3. **Weak Boundary & Error Handling:** Unchecked 1-based vs. 0-based index conversions, empty-collection updates, and out-of-range deletes lead to unhandled runtime exceptions (`IndexOutOfBoundsException`) instead of structured HTTP `404 Not Found` responses.

**Employee Payroll Service** solves these issues by isolating HTTP routing in the Controller, encapsulating all CRUD and bounds-checking logic in the Service layer, separating request DTOs from domain Models, and verifying every success and boundary path through dedicated unit and standalone MockMvc tests.

---

## 3. Key Features

- **Full CRUD REST API:** Supports retrieving all employees, retrieving by 1-based ID, creating new records, updating the primary record, and deleting records by 1-based ID.
- **Clean Layered Architecture:** Strict separation between Presentation (`controller`), Data Transfer (`dto`), Business Logic (`service`), and Domain (`model`) packages.
- **Constructor Dependency Injection:** `EmployeePayrollController` receives `EmployeePayrollService` via constructor injection, enabling fast, zero-context unit testing with standalone `MockMvc`.
- **Safe Boundary Validation:** Gracefully handles empty lists, `0`, negative IDs, and out-of-range IDs (`> list.size()`), returning `null` or structured error maps at the service layer and `404 Not Found` at the HTTP layer.
- **In-Memory List Storage with JPA/MySQL Readiness:** Uses a fast in-memory `ArrayList<EmployeePayrollModel>` for Section 2 UC3 while maintaining Spring Data JPA, Jakarta Bean Validation, and MySQL 8.0+ configuration in `pom.xml` and `application.properties` for seamless database persistence evolution.
- **46 Automated JUnit 5 Tests:** Covers DTOs, Models, Service logic, standalone MockMvc controller endpoints, and Spring Boot context initialization across 5 dedicated test classes in 5 mirroring packages.

---

## 4. Tech Stack

| Category | Technology | Version / Spec | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java | 21 LTS | Core programming language (`<java.version>21</java.version>`) |
| **Framework** | Spring Boot | 4.1.2 | Auto-configuration, DI container, embedded Tomcat server |
| **Web Layer** | Spring Web MVC (`spring-boot-starter-webmvc`) | Managed by Boot 4.1.2 | REST controllers, JSON serialization/deserialization, HTTP routing |
| **Validation** | Jakarta Bean Validation (`spring-boot-starter-validation`) | Managed by Boot 4.1.2 | Declarative payload validation support (Hibernate Validator 9.1.5) |
| **Persistence / ORM** | Spring Data JPA (`spring-boot-starter-data-jpa`) | Managed by Boot 4.1.2 | JPA/Hibernate relational mapping infrastructure |
| **Database** | MySQL Server & MySQL Connector/J | MySQL 8.0+ | Configured relational datasource (`employeepayroll_service`) |
| **Developer Tools** | Spring Boot DevTools | Runtime (optional) | Fast automatic restarts during local development |
| **Build Tool** | Apache Maven & Maven Wrapper (`mvnw` / `mvnw.cmd`) | Maven 3.9+ | Reproducible compilation, dependency management, and testing |
| **Testing** | JUnit 5 (Jupiter) & Spring Test `MockMvc` | Managed by Boot 4.1.2 | Automated unit, standalone MVC, and context-load tests |

---

## 5. Detailed System Architecture

### 5.1 Layered Component Flowchart

```mermaid
flowchart TD
    Client["REST Client (Postman / cURL / Frontend)"]

    subgraph PresentationLayer["Presentation & API Contract Layer"]
        Controller["EmployeePayrollController (/employeepayrollservice)"]
        DTO["EmployeePayrollDTO (name, salary)"]
    end

    subgraph BusinessLayer["Business Logic Layer"]
        Service["EmployeePayrollService (@Service)"]
        MemoryStore[("In-Memory Store: ArrayList of EmployeePayrollModel")]
    end

    subgraph DomainAndConfigLayer["Domain Model & Persistence Infrastructure"]
        Model["EmployeePayrollModel (name, salary)"]
        AppEntry["EmployeePayrollAppApplication (@SpringBootApplication)"]
        MySQL[("MySQL 8.0+ Datasource (employeepayroll_service)")]
    end

    Client -->|"HTTP GET / POST / PUT / DELETE (JSON)"| Controller
    Controller -->|"Deserializes @RequestBody"| DTO
    Controller -->|"Delegates CRUD calls"| Service
    Service -->|"Maps DTO to Model"| Model
    Service -->|"Reads / Mutates 1-based index"| MemoryStore
    MemoryStore -->|"Stores"| Model
    AppEntry -.->|"Bootstraps JPA / Auto-Configuration"| MySQL
```

### 5.2 Request Lifecycle Sequence Diagram (Create, Lookup & Delete)

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as EmployeePayrollController
    participant Service as EmployeePayrollService
    participant Store as employeePayrollList (ArrayList)

    Note over Client,Store: 1. Create Employee (POST /employeepayrollservice/create)
    Client->>Controller: POST /create {"name": "Lisa", "salary": 2000.0}
    Controller->>Service: addEmployeePayrollData(EmployeePayrollDTO)
    Service->>Service: Construct new EmployeePayrollModel(name, salary)
    Service->>Store: add(employee)
    Store-->>Service: stored at index 0 (ID = 1)
    Service-->>Controller: EmployeePayrollModel
    Controller-->>Client: 201 Created + JSON Body

    Note over Client,Store: 2. Lookup by 1-Based ID (GET /employeepayrollservice/get/{id})
    Client->>Controller: GET /get/1
    Controller->>Service: getEmployeePayrollDataById(1)
    Service->>Service: index = id - 1 (bounds check: 0 <= index < size)
    alt Valid Index
        Service->>Store: get(0)
        Store-->>Service: EmployeePayrollModel
        Service-->>Controller: EmployeePayrollModel
        Controller-->>Client: 200 OK + JSON Body
    else Out of Bounds (id <= 0 or id > size)
        Service-->>Controller: null
        Controller-->>Client: 404 Not Found
    end

    Note over Client,Store: 3. Delete by 1-Based ID (DELETE /employeepayrollservice/delete/{id})
    Client->>Controller: DELETE /delete/1
    Controller->>Service: deleteEmployeePayrollData(1)
    Service->>Service: index = id - 1 (bounds check)
    alt Valid Index
        Service->>Store: remove(0)
        Service-->>Controller: {"message": "Employee deleted successfully", "id": 1}
        Controller-->>Client: 200 OK + JSON Map
    else Out of Bounds
        Service-->>Controller: {"message": "Employee not found", "id": 1}
        Controller-->>Client: 404 Not Found + JSON Map
    end
```

### 5.3 Layer-by-Layer Architecture Table

| Layer | Package | Primary Class | Responsibility | Collaborators |
| :--- | :--- | :--- | :--- | :--- |
| **Bootstrap / Entry** | `com.bridgelabz.employeepayrollapp` | `EmployeePayrollAppApplication` | Launches Spring Boot auto-configuration, component scanning, and embedded web server via `@SpringBootApplication`. | Spring Context, `application.properties` |
| **Presentation (Web)** | `com.bridgelabz.employeepayrollapp.controller` | `EmployeePayrollController` | Exposes 5 REST endpoints under `/employeepayrollservice`, deserializes JSON into `EmployeePayrollDTO`, delegates to service, and builds `ResponseEntity` HTTP status codes (`200`, `201`, `404`). | `EmployeePayrollService`, `EmployeePayrollDTO`, `EmployeePayrollModel` |
| **API Contract (DTO)** | `com.bridgelabz.employeepayrollapp.dto` | `EmployeePayrollDTO` | Carries client-supplied `name` (`String`) and `salary` (`double`) fields with default (Jackson) and parameterized constructors plus getters/setters. | `EmployeePayrollController`, `EmployeePayrollService` |
| **Business Logic** | `com.bridgelabz.employeepayrollapp.service` | `EmployeePayrollService` | Manages the in-memory `List<EmployeePayrollModel>` (`ArrayList`), converts DTOs to Models, translates 1-based API IDs to 0-based indices, guards against out-of-range operations, and returns status maps on delete. | `EmployeePayrollDTO`, `EmployeePayrollModel` |
| **Domain Model** | `com.bridgelabz.employeepayrollapp.model` | `EmployeePayrollModel` | Encapsulates employee payroll domain attributes (`name`, `salary`) returned in API JSON responses and stored in memory. | `EmployeePayrollService`, `EmployeePayrollController` |
| **Configuration** | `src/main/resources` | `application.properties` | Configures MySQL JDBC URL (`employeepayroll_service`), credentials, driver (`com.mysql.cj.jdbc.Driver`), Hibernate DDL (`update`), and SQL logging. | Spring Boot DataSource & JPA Auto-Configuration |

---

## 6. Use Case Evolution Roadmap

Development progressed incrementally across dedicated GitFlow feature branches merged into `develop`:

| Section | Use Case | Feature Branch | Summary of Implementation |
| :--- | :--- | :--- | :--- |
| **Section 1** | **UC1 — Project Setup** | `feautre/Section1-UC1-Setup` | Bootstrapped the Spring Boot Maven project (`pom.xml`, Maven wrapper, `EmployeePayrollAppApplication`, MySQL `application.properties`, and base context test). |
| **Section 1** | **UC2 — Basic REST Controller** | `feature/Section1-UC2-RestController` | Implemented `EmployeePayrollController` with foundational `GET`, `POST`, `PUT`, and `DELETE` endpoints under `/employeepayrollservice`. |
| **Section 2** | **UC1 — DTO & Model Layer** | `feature/Section2-UC1-DTO` | Introduced `EmployeePayrollDTO` and `EmployeePayrollModel` to separate incoming API contracts from internal employee domain objects. |
| **Section 2** | **UC2 — Service Layer** | `feature/Section2-UC2-ServiceLayer` | Extracted business logic from the controller into `@Service` class `EmployeePayrollService` using constructor injection. |
| **Section 2** | **UC3 — In-Memory List Storage** | `feature/Section2-UC3-MemoryInList` | Added dynamic `ArrayList<EmployeePayrollModel>` CRUD storage supporting multi-record retrieval, 1-based ID lookup, first-record updates, and safe 1-based deletion with structured response maps. |

---

## 7. Complete Directory Structure

```text
EmployeePayrollService/
|-- .gitattributes
|-- .gitignore
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
|-- .mvn/
|   `-- wrapper/
|       `-- maven-wrapper.properties
`-- src/
    |-- main/
    |   |-- java/
    |   |   `-- com/
    |   |       `-- bridgelabz/
    |   |           `-- employeepayrollapp/
    |   |               |-- EmployeePayrollAppApplication.java
    |   |               |-- controller/
    |   |               |   `-- EmployeePayrollController.java
    |   |               |-- dto/
    |   |               |   `-- EmployeePayrollDTO.java
    |   |               |-- model/
    |   |               |   `-- EmployeePayrollModel.java
    |   |               `-- service/
    |   |                   `-- EmployeePayrollService.java
    |   `-- resources/
    |       `-- application.properties
    `-- test/
        `-- java/
            `-- com/
                `-- bridgelabz/
                    `-- employeepayrollapp/
                        |-- EmployeePayrollAppApplicationTests.java
                        |-- controller/
                        |   `-- EmployeePayrollControllerTest.java
                        |-- dto/
                        |   `-- EmployeePayrollDTOTest.java
                        |-- model/
                        |   `-- EmployeePayrollModelTest.java
                        `-- service/
                            `-- EmployeePayrollServiceTest.java
```

---

## 8. Test Folders, Packages & Complete File-by-File Test Suite Inventory

The automated test suite resides under `src/test/java/com/bridgelabz/employeepayrollapp/` and mirrors the exact production package hierarchy across **5 test folders/packages**, **5 test classes**, and **46 total test methods** (**45 standalone unit/MockMvc tests** + **1 Spring Boot context-load test**).

### 8.1 Test Folder & Package Overview

| # | Test Folder Path | Java Package | Test Class File | Test Type | Test Count | External DB Required |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: |
| 1 | `src/test/java/com/bridgelabz/employeepayrollapp/` | `com.bridgelabz.employeepayrollapp` | `EmployeePayrollAppApplicationTests.java` | `@SpringBootTest` Integration | **1** | Yes (MySQL) |
| 2 | `src/test/java/com/bridgelabz/employeepayrollapp/dto/` | `com.bridgelabz.employeepayrollapp.dto` | `EmployeePayrollDTOTest.java` | JUnit 5 Unit Test | **8** | No |
| 3 | `src/test/java/com/bridgelabz/employeepayrollapp/model/` | `com.bridgelabz.employeepayrollapp.model` | `EmployeePayrollModelTest.java` | JUnit 5 Unit Test | **8** | No |
| 4 | `src/test/java/com/bridgelabz/employeepayrollapp/service/` | `com.bridgelabz.employeepayrollapp.service` | `EmployeePayrollServiceTest.java` | JUnit 5 Unit Test | **16** | No |
| 5 | `src/test/java/com/bridgelabz/employeepayrollapp/controller/` | `com.bridgelabz.employeepayrollapp.controller` | `EmployeePayrollControllerTest.java` | JUnit 5 + Standalone `MockMvc` | **13** | No |
| **Total** | **5 Test Folders** | **5 Packages** | **5 Test Classes** | **Unit + MockMvc + Context** | **46** *(45 offline unit + 1 context)* | — |

---

### 8.2 File-by-File Detailed Test Suite Inventory

#### 1. `EmployeePayrollAppApplicationTests.java` (`com.bridgelabz.employeepayrollapp`) — **1 Test**
- **Path:** `src/test/java/com/bridgelabz/employeepayrollapp/EmployeePayrollAppApplicationTests.java`
- **Scope:** Verifies full Spring Boot application context initialization via `@SpringBootTest`.
- **Test Methods:**
  1. `contextLoads()` — Confirms all Spring beans, auto-configurations, and configured datasource/JPA infrastructure load without error when MySQL is running.

#### 2. `EmployeePayrollDTOTest.java` (`com.bridgelabz.employeepayrollapp.dto`) — **8 Tests**
- **Path:** `src/test/java/com/bridgelabz/employeepayrollapp/dto/EmployeePayrollDTOTest.java`
- **Scope:** Validates `EmployeePayrollDTO` constructors, getters, setters, field mutation, null/empty/whitespace names, and salary boundaries.
- **Test Methods:**
  1. `testParameterizedConstructor` — Verifies `(String, double)` constructor sets `name` and `salary`.
  2. `testDefaultConstructorInitialValues` — Verifies default constructor initializes `name` to `null` and `salary` to `0.0`.
  3. `testDefaultConstructorAndSetters` — Verifies `setName` and `setSalary` on a default-constructed DTO.
  4. `testOverwriteFieldsViaSetters` — Verifies overwriting existing field values via setters.
  5. `testZeroSalaryBoundary` — Verifies `0.0` boundary salary via both constructor and setter.
  6. `testFractionalDecimalSalary` — Verifies floating-point decimal salary precision (`45678.75`, `1234.567`).
  7. `testLargeSalaryBoundary` — Verifies large salaries (`1_000_000_000.99` and `Double.MAX_VALUE`).
  8. `testNullAndEmptyNameValues` — Verifies `null`, empty (`""`), and whitespace-only (`"   "`) name handling.

#### 3. `EmployeePayrollModelTest.java` (`com.bridgelabz.employeepayrollapp.model`) — **8 Tests**
- **Path:** `src/test/java/com/bridgelabz/employeepayrollapp/model/EmployeePayrollModelTest.java`
- **Scope:** Validates `EmployeePayrollModel` constructors, getters, setters, field mutation, null/empty/whitespace names, and salary boundaries.
- **Test Methods:**
  1. `testParameterizedConstructor` — Verifies `(String, double)` constructor assigns domain fields accurately.
  2. `testDefaultConstructorInitialValues` — Verifies default constructor initializes `name` to `null` and `salary` to `0.0`.
  3. `testDefaultConstructorAndSetters` — Verifies setting fields via `setName` and `setSalary`.
  4. `testOverwriteFieldsViaSetters` — Verifies updating already-populated model instances.
  5. `testZeroSalaryBoundary` — Verifies `0.0` boundary salary via constructor and setter.
  6. `testFractionalDecimalSalary` — Verifies fractional decimal precision (`52345.89`, `999.125`).
  7. `testLargeSalaryBoundary` — Verifies large salary values (`9_999_999_999.95` and `Double.MAX_VALUE`).
  8. `testNullAndEmptyNameValues` — Verifies `null`, empty (`""`), and whitespace-only (`"   "`) name values.

#### 4. `EmployeePayrollServiceTest.java` (`com.bridgelabz.employeepayrollapp.service`) — **16 Tests**
- **Path:** `src/test/java/com/bridgelabz/employeepayrollapp/service/EmployeePayrollServiceTest.java`
- **Scope:** Thoroughly tests all in-memory `ArrayList` CRUD behaviors, 1-based index translations, multi-record ordering, first-record update semantics, positional deletion shifts, and boundary guards.
- **Test Methods:**
  1. `testGetEmployeePayrollDataInitiallyEmpty` — Confirms fresh service starts with a non-null empty list.
  2. `testAddEmployeePayrollData` — Verifies adding a single DTO maps to `EmployeePayrollModel` and increments size to 1.
  3. `testAddMultipleEmployeesPreservesInsertionOrder` — Verifies adding 3 employees (including `0.0`, fractional, and large salaries) preserves exact insertion order and values.
  4. `testGetEmployeePayrollDataById` — Verifies 1-based lookup for IDs `1`, `2`, and `3` across multiple records.
  5. `testGetEmployeePayrollDataByInvalidIdWhenEmpty` — Confirms ID `1` on an empty list returns `null`.
  6. `testGetEmployeePayrollDataByZeroAndNegativeIds` — Confirms IDs `0`, `-1`, and `-100` return `null` on a populated list.
  7. `testGetEmployeePayrollDataByIdExceedingListSize` — Confirms IDs `3` and `99` return `null` for a 2-element list.
  8. `testUpdateEmployeePayrollData` — Verifies updating a single record replaces name/salary and maintains list size `1`.
  9. `testUpdateEmployeePayrollDataWhenMultipleExistOnlyUpdatesFirst` — Verifies `PUT` semantics only replace index `0` (ID `1`) while keeping IDs `2` and `3` untouched.
  10. `testUpdateEmployeePayrollDataWhenListIsEmpty` — Confirms updating an empty list returns `null` without mutating state.
  11. `testDeleteEmployeePayrollDataSingleRecord` — Verifies deleting the sole record returns success map and empties list.
  12. `testDeleteFirstEmployeeShiftsRemainingRecords` — Verifies deleting ID `1` from `[Alice, Bob, Charlie]` shifts list to `[Bob, Charlie]` with re-indexed 1-based IDs.
  13. `testDeleteMiddleEmployeePreservesOrder` — Verifies deleting ID `2` from `[Alice, Bob, Charlie]` leaves `[Alice, Charlie]`.
  14. `testDeleteLastEmployeePreservesPrecedingRecords` — Verifies deleting ID `3` leaves `[Alice, Bob]` and makes ID `3` return `null`.
  15. `testDeleteEmployeePayrollDataWithInvalidIdWhenEmpty` — Verifies deleting ID `1` on an empty list returns `"Employee not found"` with `id = 1`.
  16. `testDeleteEmployeePayrollDataWithZeroNegativeAndOutOfRangeIds` — Verifies deleting IDs `0`, `-5`, and `3` (`> size`) all return `"Employee not found"` with echoed IDs while leaving existing data intact.

#### 5. `EmployeePayrollControllerTest.java` (`com.bridgelabz.employeepayrollapp.controller`) — **13 Tests**
- **Path:** `src/test/java/com/bridgelabz/employeepayrollapp/controller/EmployeePayrollControllerTest.java`
- **Scope:** Standalone `MockMvc` web-layer tests verifying HTTP routes, status codes (`200`, `201`, `404`), `application/json` content types, JSON payload fields, boundary IDs, multi-record handling, and full end-to-end CRUD flows.
- **Test Methods:**
  1. `testGetAllEmployeesWhenEmpty` — `GET /` returns `200 OK`, JSON content type, and `[]`.
  2. `testGetAllEmployeesWithMultipleRecords` — `GET /` returns `200 OK` and a 3-element JSON array in insertion order.
  3. `testGetEmployeeByIdSuccess` — `GET /get/1` and `GET /get/2` return `200 OK` with exact `name` and `salary` JSON fields.
  4. `testGetEmployeeByIdNotFoundWhenEmpty` — `GET /get/1` returns `404 Not Found` on an empty list.
  5. `testGetEmployeeByIdBoundaryNotFound` — `GET /get/0`, `GET /get/-1`, and `GET /get/2` return `404 Not Found` on a 1-element list.
  6. `testCreateEmployeeSuccess` — `POST /create` returns `201 Created` with created JSON payload.
  7. `testCreateEmployeeWithBoundarySalaries` — `POST /create` handles `0.0` and fractional (`125432.85`) salaries accurately.
  8. `testUpdateEmployeeSuccess` — `PUT /update` returns `200 OK`, updates record 1, and preserves record 2.
  9. `testUpdateEmployeeWhenListIsEmptyReturnsNotFound` — `PUT /update` on an empty list returns `404 Not Found`.
  10. `testDeleteEmployeeSuccess` — `DELETE /delete/2` returns `200 OK` with `message` and `id`, and remaining list order is preserved.
  11. `testDeleteEmployeeNotFoundWhenEmpty` — `DELETE /delete/1` on an empty list returns `404 Not Found` with error JSON (`message`, `id`).
  12. `testDeleteEmployeeBoundaryIdsNotFound` — `DELETE /delete/0`, `/delete/-3`, and `/delete/2` return `404 Not Found` with error JSON while preserving existing records.
  13. `testCompleteEmployeePayrollFlow` — End-to-end CRUD workflow (`POST` → `GET /` → `GET /get/1` → `PUT /update` → `GET /get/1` → `DELETE /delete/1` → `GET /` empty).

---

## 9. REST API Documentation

**Base URL:** `http://localhost:8080/employeepayrollservice`

### Endpoint Summary

| HTTP Method | Endpoint Path | Request Body | Success Status | Not Found / Error Status | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/employeepayrollservice/` | None | `200 OK` | — | Retrieve all stored employees |
| `GET` | `/employeepayrollservice/get/{id}` | None | `200 OK` | `404 Not Found` | Retrieve single employee by 1-based ID |
| `POST` | `/employeepayrollservice/create` | `EmployeePayrollDTO` JSON | `201 Created` | — | Create and append a new employee record |
| `PUT` | `/employeepayrollservice/update` | `EmployeePayrollDTO` JSON | `200 OK` | `404 Not Found` | Update the first employee in the list |
| `DELETE` | `/employeepayrollservice/delete/{id}` | None | `200 OK` | `404 Not Found` | Delete an employee by 1-based ID |

---

### 1. Retrieve All Employees
- **Request:** `GET /employeepayrollservice/`
- **Response (`200 OK`):**
```json
[
  {
    "name": "Ashish Srivastava",
    "salary": 65000.0
  },
  {
    "name": "Rahul Verma",
    "salary": 55000.5
  }
]
```

### 2. Retrieve Employee by 1-Based ID
- **Request:** `GET /employeepayrollservice/get/{id}`
- **Path Variable:** `id` (`int`, 1-based position in the in-memory list)
- **Success Response (`200 OK`):**
```json
{
  "name": "Ashish Srivastava",
  "salary": 65000.0
}
```
- **Error Response (`404 Not Found`):** Empty body when `id <= 0` or `id > list.size()`.

### 3. Create New Employee
- **Request:** `POST /employeepayrollservice/create`
- **Headers:** `Content-Type: application/json`
- **Request Body:**
```json
{
  "name": "Rahul Verma",
  "salary": 55000.0
}
```
- **Success Response (`201 Created`):**
```json
{
  "name": "Rahul Verma",
  "salary": 55000.0
}
```

### 4. Update First Employee
- **Request:** `PUT /employeepayrollservice/update`
- **Headers:** `Content-Type: application/json`
- **Request Body:**
```json
{
  "name": "Rahul Verma",
  "salary": 58000.75
}
```
- **Success Response (`200 OK`):**
```json
{
  "name": "Rahul Verma",
  "salary": 58000.75
}
```
- **Error Response (`404 Not Found`):** Empty body when no employees exist in memory.

### 5. Delete Employee by 1-Based ID
- **Request:** `DELETE /employeepayrollservice/delete/{id}`
- **Path Variable:** `id` (`int`, 1-based position)
- **Success Response (`200 OK`):**
```json
{
  "message": "Employee deleted successfully",
  "id": 1
}
```
- **Error Response (`404 Not Found`):**
```json
{
  "message": "Employee not found",
  "id": 99
}
```

### Quick cURL Examples

```bash
# Create an employee
curl -X POST http://localhost:8080/employeepayrollservice/create \
  -H "Content-Type: application/json" \
  -d '{"name":"Ashish Srivastava","salary":65000.0}'

# List all employees
curl http://localhost:8080/employeepayrollservice/

# Get employee by ID
curl http://localhost:8080/employeepayrollservice/get/1

# Update first employee
curl -X PUT http://localhost:8080/employeepayrollservice/update \
  -H "Content-Type: application/json" \
  -d '{"name":"Ashish Srivastava","salary":72000.0}'

# Delete employee by ID
curl -X DELETE http://localhost:8080/employeepayrollservice/delete/1
```

---

## 10. Prerequisites & Setup Instructions

### Prerequisites
- **Java Development Kit (JDK):** Java 21 LTS or newer (`JAVA_HOME` configured).
- **MySQL Server:** Version 8.0+ running on `localhost:3306` (required for running the full Spring Boot application or `@SpringBootTest` context test).
- **Git:** Version 2.30+.
- **Maven:** Included via the repository's Maven Wrapper (`mvnw.cmd` on Windows, `./mvnw` on Linux/macOS); no separate global Maven installation is required.

### Clone & Checkout Source Branch

```bash
git clone https://github.com/ashishsrivastava1712/EmployeePayrollService.git
cd EmployeePayrollService
git checkout develop
```

### Database Configuration

1. Create the MySQL schema:
```sql
CREATE DATABASE IF NOT EXISTS employeepayroll_service;
```

2. Verify or update credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employeepayroll_service
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## 11. Execution Steps

### Compile & Package

**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd clean package -DskipTests
```

**Linux / macOS:**
```bash
./mvnw clean compile
./mvnw clean package -DskipTests
```

### Run the Application

**Windows (PowerShell):**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

Once started, the embedded Tomcat server listens on **`http://localhost:8080`** with all payroll endpoints mounted at **`/employeepayrollservice`**.

---

## How to Clone, Set Up & Run (For Other Users)

Anyone cloning this repository onto a new machine (reviewers, teammates, or contributors) can get up and running in a few minutes:

### 1. Check Prerequisites
- **Git** (`git --version`)
- **JDK 21 LTS** (`java -version`)
- **MySQL 8.0+** running on `localhost:3306` (`mysql --version`)
- *(Maven is bundled via `./mvnw` / `.\mvnw.cmd` — no separate Maven install required.)*

### 2. Clone the Repository
```bash
# Option A: HTTPS (recommended for quick cloning)
git clone https://github.com/ashishsrivastava1712/EmployeePayrollService.git
cd EmployeePayrollService

# Option B: SSH (if you have GitHub SSH keys configured)
git clone git@github.com:ashishsrivastava1712/EmployeePayrollService.git
cd EmployeePayrollService
```
*(If you plan to submit changes via Pull Request, click **Fork** on GitHub first and clone your forked repository URL instead.)*

### 3. Switch to the Code Branch (`develop`)
> **Important:** The default `main` branch contains only the project documentation (`README.md`). All application source code and automated tests live on the **`develop`** branch.

```bash
git fetch --all
git checkout develop
```

### 4. Configure Your Local Machine
1. Create the local MySQL schema on your machine:
   ```sql
   CREATE DATABASE IF NOT EXISTS employeepayroll_service;
   ```
2. Open `src/main/resources/application.properties` and set **your own** local MySQL username and password:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/employeepayroll_service
   spring.datasource.username=<YOUR_MYSQL_USERNAME>
   spring.datasource.password=<YOUR_MYSQL_PASSWORD>
   ```
   *(Do not commit your personal database password back to Git.)*

### 5. Run Tests & Start the Application
```bash
# 1. Verify offline unit tests (no MySQL required)
# Windows PowerShell
.\mvnw.cmd test "-Dtest=!EmployeePayrollAppApplicationTests"
# macOS / Linux
./mvnw test -Dtest='!EmployeePayrollAppApplicationTests'

# 2. Start the Spring Boot server on http://localhost:8080
# Windows
.\mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
**IDE Setup (IntelliJ IDEA / Eclipse / VS Code):** Import as a Maven project (`pom.xml`), select JDK 21, and run `com.bridgelabz.employeepayrollapp.EmployeePayrollAppApplication`.

**Verify:** Open or curl `http://localhost:8080/employeepayrollservice/` → returns `[]`.

### 6. Common First-Time Setup Tips
- **Don't see `src/` after cloning?** Run `git checkout develop` — you are still on the documentation-only `main` branch.
- **Port conflict (`8080` or `5173` already in use)?** Stop the process occupying the port or override the port locally before starting.
- **Permission error on `./mvnw` (macOS/Linux)?** Run `chmod +x mvnw` once before executing `./mvnw`.

---

## How to Start the Application

Follow these step-by-step instructions to get **Employee Payroll Service** running locally:

### Step 1: Clone & Switch to the Code Branch (`develop`)
```bash
git clone https://github.com/ashishsrivastava1712/EmployeePayrollService.git
cd EmployeePayrollService
git checkout develop
```

### Step 2: Start MySQL & Create the Database
Ensure MySQL 8+ is running on `localhost:3306`, then create the database:
```sql
CREATE DATABASE IF NOT EXISTS employeepayroll_service;
```
Update `src/main/resources/application.properties` if your MySQL username or password differs from `root`.

### Step 3: Start the Spring Boot Server
**Option A — Using Maven Wrapper (Recommended):**
```bash
# Windows (PowerShell / Command Prompt)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

**Option B — Build & Run Executable JAR:**
```bash
# Windows
.\mvnw.cmd clean package -DskipTests
java -jar target\EmployeePayrollApp-0.0.1-SNAPSHOT.jar

# macOS / Linux
./mvnw clean package -DskipTests
java -jar target/EmployeePayrollApp-0.0.1-SNAPSHOT.jar
```

**Option C — From IntelliJ IDEA / Eclipse:**
Open `src/main/java/com/bridgelabz/employeepayrollapp/EmployeePayrollAppApplication.java` and run the `main()` method.

### Step 4: Verify the Application is Running
The server starts on **`http://localhost:8080`**. Verify with `curl` or Postman:
```bash
curl http://localhost:8080/employeepayrollservice/
# Expected response: []
```

---

## 12. Testing Instructions

### 1. Full Test Suite Run (All 46 Tests — Requires Running MySQL)
Executes all 5 test classes, including the `@SpringBootTest` context-load test (`EmployeePayrollAppApplicationTests`):

```powershell
# Windows (PowerShell)
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

### 2. Offline Unit & MockMvc Test Run (45 Tests — No Database or Network Required)
Executes all 4 standalone unit and MockMvc test classes (`EmployeePayrollDTOTest`, `EmployeePayrollModelTest`, `EmployeePayrollServiceTest`, `EmployeePayrollControllerTest`) offline without requiring a live MySQL instance:

```powershell
# Windows (PowerShell)
.\mvnw.cmd test -o "-Dtest=!EmployeePayrollAppApplicationTests"

# Linux / macOS
./mvnw test -o -Dtest='!EmployeePayrollAppApplicationTests'
```

*(Note: When running under JDK 21+ with ByteBuddy dynamic agent warnings disabled in sandboxed environments, pass `-Daether.syncContext.named.factory=noop` and `-DargLine=-javaagent:<path-to-byte-buddy-agent.jar>` alongside `-o`.)*

### 3. Run an Individual Test Class

```powershell
# Run only Service Layer tests (16 tests)
.\mvnw.cmd test -Dtest=EmployeePayrollServiceTest

# Run only Controller MockMvc tests (13 tests)
.\mvnw.cmd test -Dtest=EmployeePayrollControllerTest

# Run only DTO and Model tests (16 tests)
.\mvnw.cmd test -Dtest=EmployeePayrollDTOTest,EmployeePayrollModelTest
```

### Verified Offline Unit Test Results
- `EmployeePayrollDTOTest`: **8 passed** (0 failures, 0 errors, 0 skipped)
- `EmployeePayrollModelTest`: **8 passed** (0 failures, 0 errors, 0 skipped)
- `EmployeePayrollServiceTest`: **16 passed** (0 failures, 0 errors, 0 skipped)
- `EmployeePayrollControllerTest`: **13 passed** (0 failures, 0 errors, 0 skipped)
- **Total Offline Unit/MockMvc Suite:** **45 / 45 passed** (`BUILD SUCCESS`)
- `EmployeePayrollAppApplicationTests`: **1 integration test** (`contextLoads`, intact for full DB-backed runs)

---

## 13. Author

**Ashish Srivastava**  
- **GitHub:** [https://github.com/ashishsrivastava1712](https://github.com/ashishsrivastava1712)  
- **Email:** isroasaws@gmail.com  
- **Repository:** [https://github.com/ashishsrivastava1712/EmployeePayrollService](https://github.com/ashishsrivastava1712/EmployeePayrollService)
