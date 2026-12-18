# ParkEase
## Intelligent Parking Space Booking and Management System

**Academic Project Report**  
**Implementation:** React/Vite frontend · Java/Spring Boot REST backend · MySQL database

> **Source-verification note:** This report describes the implementation found in the ParkEase workspace. Features shown only in interface copy, comments, or future-facing descriptions are not presented as implemented integrations. The current booking UI uses a payment simulator; backend Razorpay TEST endpoints are present but are not used by the current React checkout.

---

## Contents

1. [Abstract](#1-abstract)
2. [Introduction](#2-introduction)
3. [Problem Statement](#3-problem-statement)
4. [Objectives](#4-objectives)
5. [Existing System](#5-existing-system)
6. [Proposed System](#6-proposed-system)
7. [Requirements](#7-requirements)
8. [Technology Stack](#8-technology-stack)
9. [System Architecture](#9-system-architecture)
10. [Data Flow Diagrams](#10-data-flow-diagrams)
11. [Use Case Diagram](#11-use-case-diagram)
12. [Database Design](#12-database-design)
13. [Entity Relationship Diagram](#13-entity-relationship-diagram)
14. [Modules](#14-modules)
15. [Implementation Details](#15-implementation-details)
16. [API Details](#16-api-details)
17. [Installation and Configuration](#17-installation-and-configuration)
18. [Testing Methodology and Test Cases](#18-testing-methodology-and-test-cases)
19. [Results and Discussion](#19-results-and-discussion)
20. [Website Screenshots](#20-website-screenshots)
21. [Advantages and Applications](#21-advantages-and-applications)
22. [Limitations](#22-limitations)
23. [Future Scope](#23-future-scope)
24. [Conclusion](#24-conclusion)
25. [References](#25-references)

---

## 1. Abstract

ParkEase is a web-based parking space booking and management system intended to help drivers find parking facilities, inspect bay availability, reserve a specific bay for a chosen date and time, and review their bookings. The current sample dataset focuses on Telangana, India, and the interface displays prices in Indian Rupees (INR).

The browser application is implemented as a React single-page application built with Vite. It communicates with a Java 17 / Spring Boot REST API. The backend applies authentication and authorization, validates reservation windows, calculates booking amounts from the facility's hourly rate, checks time-window conflicts, and persists operational data in MySQL. A DEMO payment simulator creates a pending payment order first; only its successful outcome creates a confirmed booking and a `DEMO_SUCCESS` payment record. The interface explicitly states that no real money is involved.

The backend also contains Razorpay TEST order creation and verification services. However, the current React checkout calls the simulator endpoints, not the Razorpay endpoints. This report therefore treats the simulator as the active user-facing payment flow and describes Razorpay TEST as a separately implemented backend capability.

---

## 2. Introduction

Urban drivers often need to locate parking close to a destination and determine whether a bay will be available for the time they need. ParkEase provides a centralized interface for browsing facilities by Indian state and district, filtering by location text, checking bay types and statuses, estimating charges, and saving reservations.

The project separates responsibilities into three layers:

1. **Presentation layer:** React components and CSS render the application pages and collect user input.
2. **Service/API layer:** Spring Boot controllers expose REST endpoints; services enforce business rules and coordinate persistence.
3. **Data layer:** MySQL stores users, facilities, bays, reservations, payment records, and checkout orders.

The project is a working academic/demo application. Its database-backed search, booking, authentication, payment simulation, and selected administration APIs are implemented. Physical parking sensors, automated number-plate recognition (ANPR), FASTag entry, mapping, and production payment processing are not evidenced as operational integrations in the inspected source.

---

## 3. Problem Statement

In a manual parking workflow, drivers may have to visit a facility or contact an operator to ask about available spaces and charges. Availability can change before arrival, while booking details and payment records may be maintained separately. This can lead to unnecessary searching, uncertainty about space availability, and conflicts when multiple customers request the same bay and time period.

The project addresses the software portion of this problem by maintaining structured facility, bay, booking, and payment data; providing district-based search; checking whether a bay conflicts with existing reservations; and recording the outcome of a checkout attempt.

---

## 4. Objectives

- Provide a responsive web interface for finding parking facilities.
- Use India and Telangana as the default country and state in the current frontend.
- Support state, district, and text-based location filtering.
- Show facility address, hourly price, and available, occupied, reserved, and total bay counts.
- Allow users to select a bay type and inspect availability for a selected date/time window.
- Provide account registration, login, profile, and password-management APIs.
- Calculate reservation cost on the server using the facility rate and requested duration.
- Detect overlapping reservations and pending payment attempts.
- Preserve booking and payment information in the existing MySQL schema.
- Offer a clearly labelled DEMO payment path with success and failure outcomes.
- Provide role-protected backend operations for facility, bay, user, booking, payment, and dashboard administration.

---

## 5. Existing System

This chapter describes the operational context the project is designed to improve; it is not a claim that every parking operator currently follows one identical process.

| Typical manual or fragmented workflow | Limitation addressed by ParkEase |
|---|---|
| Driver searches for parking on arrival | Browse facilities and filter by state, district, and area/name |
| Availability is confirmed by phone or in person | Inspect bay statuses and query a requested time window |
| Reservation details are recorded separately | Store booking date, times, user, bay, amount, and booking code |
| Payment evidence is not linked to the reservation | Associate a payment record with the booking |
| Conflicting requests are difficult to coordinate | Check existing bookings and non-expired pending orders for overlapping windows |

The current application remains a demonstration system rather than a connected physical parking network. The interface includes descriptive copy about smart garages and access technologies, but the inspected code does not implement sensor, gate, camera, or vehicle-recognition integrations.

---

## 6. Proposed System

ParkEase proposes a browser-based reservation workflow:

1. The visitor searches facilities using the current country/state/district filters and an optional text query.
2. The visitor selects a facility and chooses a date, entry time, exit time, bay type, and bay.
3. The application displays a calculated estimate. The backend independently calculates and validates the amount when creating a payment order.
4. An authenticated user starts checkout. The backend creates a pending order and prevents another active pending attempt from reserving an overlapping window for the same bay.
5. In the active UI simulator, the user selects **Payment Successful** or **Payment Failed**. A successful result creates a confirmed booking and a `DEMO_SUCCESS` payment record; a failed result leaves no confirmed booking.
6. The successful booking appears in the existing **My Bookings** view. The interface presents the booking code, facility, bay, time window, amount, payment provider/method, status, and transaction reference when supplied.
7. A user can request cancellation for eligible bookings. Razorpay TEST cancellation/refund handling exists in the backend service; the demo simulator does not transfer or refund real money.

---

## 7. Requirements

### 7.1 Functional requirements

| ID | Requirement | Implementation evidence |
|---|---|---|
| FR-01 | Register and authenticate users | `/api/auth/register`, `/api/auth/login`; BCrypt password encoding and JWT issuance |
| FR-02 | Display and search parking locations | Location API, state/district query parameters, and frontend text filtering |
| FR-03 | Display facility and bay details | Location and slot response DTOs include address, rates, counts, bay type, and status |
| FR-04 | Filter availability by booking window | Date, entry time, and exit time are passed to the slots endpoint |
| FR-05 | Estimate booking charges | Hourly price × minutes ÷ 60, rounded to two decimals |
| FR-06 | Prevent invalid or overlapping reservations | Past-date, minimum-duration, slot-status, booking-overlap, pending-order, and amount checks |
| FR-07 | Simulate payment success or failure | Demo payment order and outcome APIs |
| FR-08 | Confirm only successful demo checkout | Booking creation occurs after a successful simulator outcome |
| FR-09 | View and cancel own bookings | Authenticated booking list and cancellation endpoints |
| FR-10 | Manage profile and password | Authenticated user endpoints |
| FR-11 | Provide administration APIs | Role-protected dashboard, user, booking, facility, bay, and payment operations |
| FR-12 | Provide Razorpay TEST backend capability | Test-only order creation, signature verification, payment validation, and cancellation/refund service methods |

### 7.2 Non-functional requirements

| Category | Requirement / current design |
|---|---|
| Security | Stateless JWT authentication; BCrypt password hashing; role-based authorization for administrative routes |
| Data integrity | Foreign keys, unique constraints, transactions, server-side price calculation, and conflict checks |
| Usability | Blue-and-white visual palette, responsive navigation and layouts, clear status labels, INR formatting |
| Availability | A health endpoint reports backend status; the frontend displays whether its API check succeeded |
| Maintainability | Controllers, DTOs, services, repositories, entities, and security code are separated by responsibility |
| Compatibility | Java 17 is declared in Maven; frontend dependencies and scripts are declared in `frontend/package.json` |
| Privacy | Passwords are excluded from JSON serialization; payment credentials are configured on the backend |

These are implementation characteristics, not a formal certification against a security or accessibility standard.

### 7.3 Hardware and software requirements

**Development baseline**

- A modern desktop/laptop with a supported Windows, macOS, or Linux environment.
- Java Development Kit (JDK) 17 or later compatible with the project configuration.
- Node.js and npm compatible with the declared Vite version.
- MySQL Server with permission to create/use the `parkease_db` database.
- A modern browser with JavaScript enabled.
- VS Code or another Java/JavaScript-capable editor (the project configuration does not require VS Code specifically).

No measured minimum CPU, RAM, or disk specification is declared by the source project.

---

## 8. Technology Stack

| Layer | Technology | Role in ParkEase |
|---|---|---|
| Frontend | React `^19.3.1` | UI composition and local page/form state |
| Frontend tooling | Vite `^8.4.4` | Development server and production bundling |
| UI styling | CSS | Blue-and-white theme, cards, forms, responsive layouts |
| Browser language | JavaScript / JSX | Frontend behavior and components |
| Backend language | Java 17 | REST API and business rules |
| Backend framework | Spring Boot `4.2.0` | Application runtime and configuration |
| REST / HTTP | Spring Web MVC | JSON API controllers |
| Persistence | Spring Data JPA / Hibernate | Entity persistence and repository queries |
| Security | Spring Security | Stateless JWT authentication and role checks |
| Validation | Jakarta Bean Validation | Request validation |
| Production database | MySQL Connector/J | JDBC connectivity to MySQL |
| Automated tests | JUnit 5, Mockito, Spring Boot test dependencies | Backend unit/service tests |
| Test database dependency | H2, MySQL compatibility mode | Available to tests; test properties configure an in-memory H2 database |
| Database scripts | MySQL SQL | Schema creation and idempotent demo data seeding |

---

## 9. System Architecture

### 9.1 Logical architecture

```mermaid
flowchart LR
    U[Driver or Administrator] --> B[Browser]
    B --> F[React SPA<br/>Vite development server]
    F -->|/api requests| C[Spring Boot REST Controllers]
    C --> S[Application Services]
    S --> R[Spring Data JPA Repositories]
    R --> DB[(MySQL parkease_db)]
    S -->|Razorpay TEST APIs<br/>backend capability only| RP[Razorpay Test Gateway]
    S -->|DEMO outcome processing| SIM[DEMO Simulator]
    SIM --> R
```

**Figure 7. System architecture.**

![Figure 7. System architecture](Diagrams/system-architecture.png)

In development, Vite serves the frontend on port `5173` and proxies `/api` requests to Spring Boot on port `8080`. The frontend checks `/api/health` and loads backend data when the API is reachable. It initializes with local sample data for browsing/demo presentation if the backend is offline; payment checkout explicitly requires the backend and a server-authenticated user.

### 9.2 Source layout

```text
ParkEase/
├── frontend/
│   ├── images/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   └── main.jsx
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── backend/
│   ├── src/main/java/com/parkease/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   ├── src/main/resources/application.properties
│   ├── src/test/
│   └── pom.xml
├── database/
│   ├── parkease_db.sql
│   └── sample-data.sql
└── documentation/
    ├── PROJECT_REPORT.md
    ├── Diagrams/
    └── Screenshots/
```

---

## 10. Data Flow Diagrams

### 10.1 Context diagram (Level 0)

```mermaid
flowchart LR
    Driver[Driver] -->|Search, account, reservation, payment outcome| PE((ParkEase))
    PE -->|Facilities, bay status, booking and payment result| Driver
    Admin[Administrator] -->|Management requests| PE
    PE -->|Dashboard and management data| Admin
    PE <--> |Application records| DB[(MySQL)]
    PE -.->|Optional TEST order and verification calls| Gateway[Razorpay TEST Gateway]
```

**Figure 8. ParkEase context data flow (Level 0).**

![Figure 8. ParkEase context data flow](Diagrams/dfd-context.png)

The Razorpay connection is an optional backend capability. The current frontend checkout uses the simulator and therefore does not call the external gateway.

### 10.2 Reservation data flow (Level 1)

```mermaid
flowchart TD
    D[Driver] --> F[1. Search facilities and inspect bays]
    F --> L[(Facility and slot records)]
    F --> D
    D --> B[2. Submit selected facility, bay, date and time]
    B --> V[3. Authenticate and validate request]
    V --> Q[4. Recalculate price and check time conflicts]
    Q --> O[(Pending payment order)]
    D --> P[5. Choose simulator outcome]
    P -->|Failed| X[Mark order failed; do not create booking]
    P -->|Successful| C[6. Create confirmed booking and DEMO_SUCCESS payment]
    C --> M[(Bookings and payments)]
    C --> D2[7. Return booking to My Bookings]
    D2 --> D
```

**Figure 9. Reservation data flow (Level 1).**

![Figure 9. Reservation data flow](Diagrams/dfd-reservation.png)

### 10.3 Booking/payment sequence

```mermaid
sequenceDiagram
    actor Driver
    participant UI as React UI
    participant API as Spring Boot API
    participant DB as MySQL
    Driver->>UI: Select bay and submit checkout
    UI->>API: POST /api/payments/demo/orders
    API->>DB: Validate bay/window and persist PENDING order
    API-->>UI: Order ID, amount, facility and bay details
    UI-->>Driver: Show DEMO payment dialog and outcome choices
    Driver->>UI: Select success or failure
    UI->>API: POST /api/payments/demo/orders/{orderId}/simulate
    alt Successful outcome
        API->>DB: Save CONFIRMED booking and DEMO_SUCCESS payment
        API->>DB: Mark payment order PAID
        API-->>UI: Booking response
        UI-->>Driver: Navigate to My Bookings
    else Failed outcome
        API->>DB: Mark order FAILED
        API-->>UI: Failure result; no booking
        UI-->>Driver: Show retry guidance
    end
```

**Figure 10. Booking and payment sequence.**

![Figure 10. Booking and payment sequence](Diagrams/payment-sequence.png)

---

## 11. Use Case Diagram

```mermaid
flowchart LR
    Driver([Driver])
    Admin([Administrator])
    Search((Search facilities))
    Inspect((Inspect bays and availability))
    Register((Register / sign in))
    Reserve((Select bay and schedule))
    Pay((Simulate payment))
    Bookings((View bookings))
    Cancel((Cancel booking))
    Profile((Update profile / password))
    Dashboard((View dashboard metrics))
    Users((Manage users and roles))
    Facilities((Manage facilities and bays))
    AdminBookings((Manage bookings))
    Payments((Review payments))

    Driver --- Search
    Driver --- Inspect
    Driver --- Register
    Driver --- Reserve
    Driver --- Pay
    Driver --- Bookings
    Driver --- Cancel
    Driver --- Profile

    Admin --- Dashboard
    Admin --- Users
    Admin --- Facilities
    Admin --- AdminBookings
    Admin --- Payments
    Admin --- Search
    Admin --- Inspect
```

**Figure 11. ParkEase use case diagram.**

![Figure 11. ParkEase use case diagram](Diagrams/use-case.png)

The administration use cases above are backed by protected APIs. The inspected React application does **not** contain a dedicated admin dashboard or management page; those operations require an API client or a future admin UI.

---

## 12. Database Design

The schema script creates the `parkease_db` database using `utf8mb4` and InnoDB tables. The backend maps entities to the same table names. Hibernate is configured with `ddl-auto=update`; the checked-in SQL script provides an explicit schema and a separate demo-data seed.

### 12.1 Tables

| Table | Primary key | Purpose and important fields |
|---|---|---|
| `users` | `user_id` | Name, unique email, phone, password hash, role, creation timestamp |
| `parking_locations` | `location_id` | Country/state/district/city/area, address, total bay count, hourly price, description |
| `parking_slots` | `slot_id` | Facility foreign key, bay number, bay type, operational status |
| `bookings` | `booking_id` | Unique booking code, user and slot foreign keys, date/time range, amount, booking status |
| `payments` | `payment_id` | One payment record per booking, amount, method, status, timestamp, transaction reference, provider |
| `payment_orders` | `payment_order_id` | Pending/processed checkout order, user and slot, optional booking, schedule, amount, currency, idempotency key, gateway/simulator IDs and expiry |

### 12.2 Constraints and integrity

- User email is unique.
- A slot number is unique within one parking facility.
- Booking code is unique.
- Each booking has at most one payment record (`payments.booking_id` is unique).
- Payment-order IDs and idempotency keys are unique. A payment-order booking link is also unique when present.
- Foreign keys connect slots to facilities, bookings to users and slots, payments to bookings, and payment orders to users, slots, and optionally bookings.
- Facility deletion cascades to its slots; user or slot deletion cascades to related bookings/orders as declared in the SQL.
- Payment status is stored as a string column in the source schema; Java persists enum names.
- Booking/payment/order timestamps are populated by entity lifecycle hooks or SQL defaults.

### 12.3 Status values

| Entity | Values in source |
|---|---|
| User role | `USER`, `ADMIN` |
| Slot type | `STANDARD`, `COMPACT`, `SUV`, `EV_CHARGING`, `HANDICAP` |
| Slot status | `AVAILABLE`, `OCCUPIED`, `RESERVED` |
| Booking status | `CONFIRMED`, `ACTIVE`, `COMPLETED`, `CANCELLED` |
| Payment status | `PAID`, `DEMO_SUCCESS`, `PENDING`, `REFUNDED`, `FAILED` |
| Payment-order status | `PENDING`, `PAID`, `FAILED`, `EXPIRED` |
| Payment method | `CARD`, `UPI`, `NET_BANKING`, `WALLET` |

### 12.4 Demo seed data

`database/sample-data.sql` contains idempotent inserts for demo users and ten Telangana facilities, followed by bay inserts protected against duplicate facility/bay pairs. Locations are marked `[DEMO]`. Seeded sample areas include Hitech City, Madhapur, Gachibowli, Ameerpet, Kukatpally, Hanamkonda, and Kazipet; additional facilities are listed for Karimnagar, Khammam, and Nizamabad. The sample hourly prices range from ₹20 to ₹50. The script describes sample records; counts in a live database may differ if rows have been edited or removed.

### 12.5 Relationship summary

- One user can own many bookings.
- One facility contains many parking slots.
- One slot can be referenced by many bookings over different time windows.
- One booking has zero or one payment record in the schema; newly completed checkout creates one.
- One user and one slot can each be associated with many payment orders.
- A payment order may be linked to zero or one booking; successful processing links it to the resulting booking.

---

## 13. Entity Relationship Diagram

```mermaid
erDiagram
    USERS {
        BIGINT user_id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR password
        VARCHAR role
        TIMESTAMP created_at
    }
    PARKING_LOCATIONS {
        BIGINT location_id PK
        VARCHAR location_name
        VARCHAR country
        VARCHAR state
        VARCHAR district
        VARCHAR city
        VARCHAR area
        VARCHAR address
        INT total_slots
        DECIMAL price_per_hour
    }
    PARKING_SLOTS {
        BIGINT slot_id PK
        BIGINT location_id FK
        VARCHAR slot_number
        VARCHAR slot_type
        VARCHAR status
    }
    BOOKINGS {
        BIGINT booking_id PK
        VARCHAR booking_code UK
        BIGINT user_id FK
        BIGINT slot_id FK
        DATE booking_date
        TIME entry_time
        TIME exit_time
        DECIMAL total_amount
        VARCHAR booking_status
    }
    PAYMENTS {
        BIGINT payment_id PK
        BIGINT booking_id FK_UK
        DECIMAL amount
        VARCHAR payment_method
        VARCHAR payment_status
        DATETIME payment_date
        VARCHAR transaction_ref
        VARCHAR payment_provider
    }
    PAYMENT_ORDERS {
        BIGINT payment_order_id PK
        VARCHAR razorpay_order_id UK
        VARCHAR idempotency_key UK
        BIGINT user_id FK
        BIGINT slot_id FK
        BIGINT booking_id FK_UK
        DATE booking_date
        DECIMAL total_amount
        VARCHAR order_status
        DATETIME expires_at
    }

    USERS ||--o{ BOOKINGS : creates
    PARKING_LOCATIONS ||--o{ PARKING_SLOTS : contains
    PARKING_SLOTS ||--o{ BOOKINGS : reserved_for
    BOOKINGS ||--o| PAYMENTS : has
    USERS ||--o{ PAYMENT_ORDERS : initiates
    PARKING_SLOTS ||--o{ PAYMENT_ORDERS : requested_for
    PAYMENT_ORDERS o|--o| BOOKINGS : confirms
```

**Figure 12. ParkEase entity relationship diagram.**

![Figure 12. ParkEase entity relationship diagram](Diagrams/er-diagram.png)

---

## 14. Modules

### 14.1 Authentication and authorization

Registration creates a `USER` account, normalizes email, encodes the password using BCrypt, and returns a JWT with user details. Login authenticates credentials and returns a token. The frontend stores the token and user summary in browser local storage and sends the token as a Bearer authorization header. Administrative endpoints require the `ADMIN` role. The API also supports reading the current user, profile updates, and password changes.

### 14.2 Facility discovery

The frontend defaults to India and Telangana and presents a state selector, a district selector, and an area/name search. The backend supplies distinct states and districts and searches the facility table using optional state, district, and search filters. Location response data includes address, rate, total bays, and counts by operational status.

### 14.3 Bay and availability management

Facilities own bays identified by a number and type. The interface filters bay cards by type and status. A time-window availability request includes a date and both times; the backend rejects partial windows and invalid order, then marks bays unavailable when a confirmed/active booking overlaps the requested interval.

### 14.4 Booking and pricing

The current public API does not expose a standalone `POST /api/bookings` route. Booking creation is invoked by a successful payment-processing service. The service validates that the date is not in the past, exit is after entry, and the booking lasts at least 30 minutes. It recalculates the total using the facility's price per hour and rounds to two decimal places. A generated booking code uses the `PK-` prefix.

### 14.5 DEMO payment simulator

The current UI shows the amount and reservation details in a modal labelled **“DEMO PAYMENT – NO REAL MONEY INVOLVED.”** The initial request creates a pending order with an expiry and idempotency key. The server checks the selected bay/facility relationship, recalculates the price, validates the requested amount, and checks for overlapping pending orders. On success, the existing booking service persists a `CONFIRMED` booking and a payment with provider `DEMO_SIMULATOR` and status `DEMO_SUCCESS`. On failure, the order is marked failed and no confirmed booking is returned. The UI updates its bookings list and navigates to My Bookings after success.

### 14.6 Razorpay TEST backend

The backend has separate TEST-only order and verification APIs. The service requires a key ID beginning with `rzp_test_`, creates a gateway order in paise, verifies the HMAC signature on the backend, fetches and validates the gateway payment's order ID, amount, currency, and status, and only then creates a booking. The current frontend's `handleConfirmBooking` and `handleDemoPayment` call `/api/payments/demo/...`; no Razorpay Checkout script or Razorpay UI integration is present in the inspected React source.

### 14.7 My Bookings and cancellation

The frontend's existing booking view displays booking ID/code, facility, selected bay, date, time range, duration, amount, status, payment provider/method, and transaction reference when available. It distinguishes `DEMO_SIMULATOR`, `RAZORPAY_TEST`, and legacy demo records. Confirmed or active bookings expose a cancellation button. Cancellation behavior and payment/refund handling are implemented server-side.

### 14.8 Administration

Protected APIs provide dashboard counts/revenue, user listing and role changes, booking listing/status changes, payment review, facility CRUD, and bay CRUD/status updates. The React SPA contains no administrator-specific dashboard or management screens in the inspected implementation.

---

## 15. Implementation Details

### 15.1 Frontend

`frontend/src/main.jsx` mounts the React application. `frontend/src/App.jsx` contains the current page state, forms, facility filters, slot selection, booking flow, demo payment dialog, and My Bookings view. `frontend/src/App.css` defines the color tokens, cards, status treatments, navigation, modal, and responsive breakpoints. The page state is handled inside the app rather than through a separate routing library.

The user-facing search and checkout format currency with the `en-IN` locale and `INR`. The frontend initializes with local Telangana sample locations and sample bays, then requests live API data after `/api/health` succeeds. The “Demo Mode” fallback is for browsing/auth presentation; booking checkout requires an online backend and a real server-issued token.

### 15.2 Backend

The Spring Boot application starts from `ParkEaseApplication`. Controllers define HTTP routes and DTOs define request/response shapes. Services implement authentication, filtering, availability, booking, payment, user, and administrative rules. Spring Data repositories perform database reads/writes. A global exception handler maps application errors to structured API responses.

The security configuration disables server-side HTTP sessions, uses a JWT filter, allows health/authentication and read-only location/slot routes as configured, and requires authentication for other endpoints. Administrative APIs additionally require the admin role.

### 15.3 Database implementation

`database/parkease_db.sql` declares the main tables, keys, indexes, defaults, and foreign keys. `database/sample-data.sql` inserts demo accounts, locations, and bays using duplicate checks. The backend uses JPA entities corresponding to these tables and is configured to update the schema at application startup. For a controlled deployment, schema migration tooling and reviewed migrations would be preferable to automatic schema updates.

### 15.4 Pricing and conflict rules

The server is authoritative for the amount. It uses a decimal rate and duration in minutes:

```text
amount = price_per_hour × duration_minutes ÷ 60
rounding = 2 decimal places, HALF_UP
```

A booking conflicts when the same slot and date has an existing `CONFIRMED` or `ACTIVE` booking where:

```text
existing.entry_time < requested.exit_time
AND existing.exit_time > requested.entry_time
```

Pending payment orders with a future expiry also block overlapping checkout attempts. The source sets payment-order expiry to 20 minutes.

### 15.5 Project files referenced

- Frontend: [`App.jsx`](../frontend/src/App.jsx), [`App.css`](../frontend/src/App.css), [`main.jsx`](../frontend/src/main.jsx), [`vite.config.js`](../frontend/vite.config.js), [`package.json`](../frontend/package.json)
- Backend configuration: [`pom.xml`](../backend/pom.xml), [`application.properties`](../backend/src/main/resources/application.properties)
- Database: [`parkease_db.sql`](../database/parkease_db.sql), [`sample-data.sql`](../database/sample-data.sql)
- Core backend source: `backend/src/main/java/com/parkease/{controller,service,repository,entity,security,dto}`

---

## 16. API Details

All routes are rooted at `/api`. Unless stated otherwise, protected routes require `Authorization: Bearer <JWT>`. JSON endpoints use `Content-Type: application/json`.

### 16.1 Health and authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/health` | Public | Backend status and timestamp (does not verify database connectivity) |
| `POST` | `/api/auth/register` | Public | Create a user account |
| `POST` | `/api/auth/login` | Public | Authenticate and issue a JWT |
| `GET` | `/api/auth/me` | Authenticated | Return the current user profile |

### 16.2 Facilities and bays

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/locations?state=&district=&search=` | Public | Search facilities with optional filters |
| `GET` | `/api/locations/states` | Public | List distinct states |
| `GET` | `/api/locations/districts?state=` | Public | List districts, optionally for a state |
| `GET` | `/api/locations/{id}` | Public | Get one facility |
| `GET` | `/api/locations/{id}/slots?status=&slotType=&date=&entryTime=&exitTime=` | Public | List bay data and optional time-window availability |
| `POST` | `/api/locations` | Admin | Create a facility |
| `PUT` | `/api/locations/{id}` | Admin | Update a facility |
| `DELETE` | `/api/locations/{id}` | Admin | Delete a facility |
| `POST` | `/api/locations/{id}/slots` | Admin | Add a bay |
| `GET` | `/api/slots/{slotId}` | Public | Get one bay |
| `PUT` | `/api/slots/{slotId}` | Admin | Update a bay |
| `PATCH` | `/api/slots/{slotId}/status` | Admin | Change a bay status |
| `DELETE` | `/api/slots/{slotId}` | Admin | Delete a bay |

Time-window query parameters must be supplied together. The backend supports `AVAILABLE`, `OCCUPIED`, `RESERVED` bay statuses and the declared bay types.

### 16.3 Bookings and user profile

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/bookings?status=` | Authenticated | List the caller's bookings, optionally filtered by status |
| `GET` | `/api/bookings/{id}` | Owner or Admin | Get a booking |
| `GET` | `/api/bookings/code/{bookingCode}` | Owner or Admin | Look up a booking by code |
| `PATCH` | `/api/bookings/{id}/cancel` | Owner or Admin | Cancel a booking and invoke applicable payment handling |
| `GET` | `/api/users/me` | Authenticated | Get profile |
| `PUT` | `/api/users/me` | Authenticated | Update profile |
| `PUT` | `/api/users/me/password` | Authenticated | Change password |

### 16.4 Payments

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/payments/demo/orders` | Authenticated | Create/reuse a pending simulator order |
| `POST` | `/api/payments/demo/orders/{orderId}/simulate` | Authenticated | Submit `SUCCESS` or `FAILED` simulator result |
| `POST` | `/api/payments/orders` | Authenticated | Create a Razorpay TEST order |
| `POST` | `/api/payments/verify` | Authenticated | Verify Razorpay order/payment/signature and confirm booking |
| `POST` | `/api/payments/orders/{orderId}/cancel` | Authenticated | Cancel a pending Razorpay order |
| `GET` | `/api/payments` | Authenticated | List the caller's payment records |
| `GET` | `/api/payments/booking/{bookingId}` | Owner or Admin | Get payment for a booking |

The demo order request includes `locationId`, `slotId`, `bookingDate`, `entryTime`, `exitTime`, `paymentMethod`, `expectedAmount`, and `idempotencyKey`. The backend validates these values against persisted facility/bay pricing and availability. The simulator outcome body contains `outcome` with `SUCCESS` or `FAILED`.

### 16.5 Administration

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/admin/dashboard` | Admin | Aggregate user, facility, bay, booking, and revenue metrics |
| `GET` | `/api/admin/users` | Admin | List users |
| `GET` | `/api/admin/users/{id}` | Admin | Get one user |
| `PATCH` | `/api/admin/users/{id}/role` | Admin | Change a user's role |
| `GET` | `/api/admin/bookings?status=` | Admin | List bookings |
| `PATCH` | `/api/admin/bookings/{id}/status` | Admin | Update booking status |
| `GET` | `/api/admin/payments` | Admin | List payment records |

---

## 17. Installation and Configuration

The following is a source-based local development procedure. It assumes MySQL, Java, and Node.js are already installed; this documentation task did not install software or run the application.

### 17.1 Prepare MySQL

1. Start MySQL and connect using an account allowed to create the application database.
2. Execute `database/parkease_db.sql` to create the database and tables.
3. Optionally execute `database/sample-data.sql` to add the labelled Telangana demo dataset.
4. Configure backend database connection values for the local environment. Do not rely on development defaults for a shared or production environment.

The sample SQL uses existence checks to avoid inserting the same named facilities and bay numbers repeatedly. It does not create live occupancy or sensor data.

### 17.2 Configure backend environment

The backend reads settings from `backend/src/main/resources/application.properties`. Spring environment overrides can be provided for:

| Environment variable | Purpose |
|---|---|
| `SERVER_PORT` | Backend HTTP port; default is 8080 |
| `SPRING_DATASOURCE_URL` | MySQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | MySQL username |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password |
| `JWT_SECRET` | Signing secret for JWTs; replace the development fallback |
| `JWT_EXPIRATION_MS` | JWT lifetime in milliseconds |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins |
| `RAZORPAY_KEY_ID` | Razorpay TEST public key identifier for backend TEST APIs |
| `RAZORPAY_KEY_SECRET` | Razorpay TEST secret; backend only |

Do not put the Razorpay secret in React code, browser storage, or a committed file. Use only Razorpay TEST credentials if testing those backend endpoints. The active React checkout is the local demo simulator, which does not charge a gateway.

### 17.3 Start the backend

From PowerShell:

```powershell
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

The default server port is `8080`; `GET http://localhost:8080/api/health` is the health endpoint.

### 17.4 Start the frontend

In a second terminal:

```powershell
Set-Location .\frontend
npm ci
npm run dev
```

Vite is configured for port `5173` with `strictPort: true` and proxies `/api` to `http://localhost:8080`. If port 5173 is occupied, stop or reconfigure the existing process rather than deleting project files.

### 17.5 Build and test commands

```powershell
# Frontend production build
Set-Location .\frontend
npm run build

# Backend tests
Set-Location ..\backend
.\mvnw.cmd test
```

`frontend/package.json` does not declare a frontend unit-test or lint script. The backend Maven project declares Java 17 and a test suite. For deployments, review secrets, CORS origins, database privileges, HTTPS, schema migration strategy, and the JWT signing key.

---

## 18. Testing Methodology and Test Cases

### 18.1 Existing automated test coverage

The repository includes service-level tests for demo checkout, Razorpay order/payment handling, and signature verification. Existing Surefire XML reports present in the workspace record **12 tests total: 12 passed, 0 failures, 0 errors** (4 demo payment tests, 7 Razorpay payment tests, and 1 signature verifier test). These are retained reports, not a test run performed as part of this documentation-only task.

The test properties configure an in-memory H2 database in MySQL compatibility mode, but the inspected payment service test classes use Mockito mocks. These tests are focused on service behavior and are not an end-to-end browser-to-MySQL suite.

### 18.2 Test cases

| ID | Scenario | Expected result | Evidence / status |
|---|---|---|---|
| TC-01 | Register with a new email | Account is stored with encoded password and a JWT response | Auth implementation present; not rerun for this report |
| TC-02 | Register with an existing email | Conflict response; no duplicate account | Duplicate check present in `AuthService` |
| TC-03 | Search by state/district/text | Only matching facilities are returned | Location API and repository search present |
| TC-04 | Query bay availability for a complete window | Overlapping confirmed/active reservations are excluded as available | Availability service/repository logic present |
| TC-05 | Submit only part of a requested time window | Request is rejected | Validation present in `ParkingSlotService` |
| TC-06 | Create demo order with an altered amount | Request is rejected; no order is saved | `DemoPaymentServiceTest` covers server-side amount validation |
| TC-07 | Submit successful demo payment | Order becomes paid; booking is confirmed; payment status is `DEMO_SUCCESS` | `DemoPaymentServiceTest` covers success path |
| TC-08 | Submit failed demo payment | Order becomes failed; no booking is created | `DemoPaymentServiceTest` covers failure path |
| TC-09 | Retry a completed payment order | Existing result is returned or an incompatible retry is rejected | Idempotency/order status logic present |
| TC-10 | Verify valid Razorpay TEST payment | Captured matching payment produces booking | `RazorpayPaymentServiceTest` covers verified-payment path |
| TC-11 | Submit invalid Razorpay signature | Verification fails and no booking is created | Signature and payment service tests cover rejection |
| TC-12 | Submit non-captured or mismatched gateway payment | Booking is not created | Gateway validation in service and tests |
| TC-13 | Use a live Razorpay key prefix | Order creation is rejected | `RazorpayPaymentServiceTest` covers live-key rejection |
| TC-14 | Cancel an owned booking | Booking is cancelled; slot/payment handling follows provider/status logic | Backend cancellation implementation present |
| TC-15 | Call an admin endpoint as a non-admin | Access is denied | Spring Security role configuration present |

### 18.3 Manual acceptance sequence

For a live local verification, use a test account and a demo facility:

1. Start MySQL, Spring Boot, and Vite.
2. Confirm the UI shows the live API state.
3. Sign in, choose a district/facility, and select an available bay.
4. Set a valid date and a time window of at least 30 minutes.
5. Check the displayed amount against the hourly rate and duration.
6. Press **Pay Now** and check the DEMO warning and order details.
7. Choose **Payment Successful**; verify the new `CONFIRMED` booking, `DEMO_SUCCESS` payment, and My Bookings redirect.
8. Repeat using **Payment Failed**; verify no confirmed booking or paid simulator payment appears.
9. Check cancellation with an eligible test booking.

The above is a recommended procedure, not a new test execution claimed by this report.

---

## 19. Results and Discussion

The inspected implementation contains a complete database-backed path for facility search, bay inspection, server-side booking validation, pending demo orders, success/failure simulation, persisted booking/payment records, booking listing, and cancellation. The current UI has a visibly labelled demo payment dialog and the success handler updates local booking state before navigating to the booking page.

Backend code also includes a distinct Razorpay TEST service. That code verifies the server-side signature and gateway payment fields before it creates a booking. Its existence should not be confused with the active UI checkout: the current React source invokes the demo order/simulate endpoints.

The current data script supplies a demonstrative Telangana catalogue. It is not a feed from physical garages. Likewise, the dashboard and facility-management API routes are implemented, while a corresponding admin user interface is not present in the inspected frontend.

---

## 20. Website Screenshots

The following are genuine screenshots supplied in `documentation/Screenshots/`. They are embedded below in the same logical order as the user workflow. The screenshots are kept as captured and may show the project's demo account or demo booking data.

### Figure 1. Home Page

**Caption:** Figure 1. ParkEase Home Page.  

![Figure 1. ParkEase Home Page](Screenshots/home.png)

**Purpose:** Introduces ParkEase and exposes quick search, facility cards, and navigation.  

### Figure 2. Login and Registration

**Caption:** Figure 2. User Login and Registration.  

![Figure 2. User Login and Registration](Screenshots/login.png)

**Purpose:** Shows the sign-in and create-account controls.  

### Figure 3. Parking Facilities

**Caption:** Figure 3. Telangana Parking Facilities.  

![Figure 3. Telangana Parking Facilities](Screenshots/parkingareas.png)

**Purpose:** Shows state and district filters, demo facility cards, addresses, INR hourly rates, and availability summaries.

### Figure 4. Available Bays and Booking Checkout

**Caption:** Figure 4. Bay Availability and Booking Checkout.  

![Figure 4. Bay Availability and Booking Checkout](Screenshots/availability.png)

**Purpose:** Shows facility and schedule filters, bay statuses, a selected bay, the checkout summary, and the DEMO payment notice.

### Figure 5. DEMO Payment

**Caption:** Figure 5. DEMO Payment Simulation.  

![Figure 5. DEMO Payment Simulation](Screenshots/payment.png)

**Purpose:** Shows the amount and reservation summary with the success/failure simulation choices.  

### Figure 6. My Bookings

**Caption:** Figure 6. My Bookings.  

![Figure 6. My Bookings](Screenshots/mybookings.png)

**Purpose:** Shows booking status, booking code, facility/bay, schedule, amount, payment provider/status, and cancellation option if applicable.  

---

## 21. Advantages and Applications

### Advantages

- Centralized discovery of facilities and bays.
- State/district/text filtering suited to the included Indian demo dataset.
- Bay-level status and time-window availability checks.
- Server-calculated pricing rather than trusting the browser estimate.
- Pending-order expiry and idempotency support for checkout.
- Clear distinction between demo payment and gateway/test payment records.
- Existing reservation and payment records can be reviewed together.
- Backend security separates public discovery endpoints from authenticated actions and admin operations.

### Potential applications

- Academic demonstration of a multi-tier booking system.
- Prototype for a parking operator's reservation workflow.
- Demonstration of REST APIs, persistence, authentication, and payment-flow design.
- Foundation for a future facility-management portal or connected parking deployment.

---

## 22. Limitations

1. **Demo checkout is not a transaction.** `DEMO_SUCCESS` records an outcome selected in the UI; it does not represent money received.
2. **Razorpay is not connected to the active frontend flow.** Backend TEST APIs exist, but the current UI uses the simulator.
3. **Demo location and bay records are sample data.** Availability is only as current as the database and application records.
4. **No sensor or gate integration is evidenced.** ANPR, FASTag, EV charging, CCTV, and 24/7 access mentioned in marketing/sample descriptions are not shown as implemented device integrations.
5. **No map/geolocation workflow is present in the inspected React source.**
6. **No dedicated admin UI is present.** Administration is exposed through protected backend endpoints.
7. **No frontend automated test script is declared in the package manifest.**
8. **Availability is based on stored status and reservation overlap.** It is not synchronized with a physical bay sensor.
9. **Time windows are represented using local date/time fields and must have exit after entry.** Overnight reservations are not supported by the current validation rule.
10. **Automatic database schema update is configured.** A production deployment should use reviewed schema migrations and a controlled release process.
11. **Revenue aggregation counts payments with status `PAID`.** Demo payment records use `DEMO_SUCCESS` and are not counted by that particular aggregation.
12. **No production operations guarantees are declared.** Monitoring, backups, audit retention, rate limiting, and deployment topology require additional work.

---

## 23. Future Scope

- Add a dedicated, role-aware administrator dashboard and facility/bay management UI.
- Connect the current React checkout to Razorpay TEST Checkout, then conduct a separate security and operational review before any production gateway.
- Add database migration tooling and environment-specific configuration profiles.
- Add frontend component and end-to-end tests, plus integration tests against a disposable database.
- Integrate maps, distance sorting, and geocoding with a properly configured provider.
- Add physical sensor/IoT interfaces and a clearly defined source of authoritative live occupancy data.
- Support overnight bookings, configurable booking increments, grace periods, and richer pricing rules.
- Add booking QR passes, receipts, notifications, and an audit trail.
- Add administrative revenue reporting that distinguishes settled, demo, failed, and refunded records.
- Add explicit privacy, retention, backup, monitoring, and accessibility requirements.
- Expand the verified facility catalogue beyond the current Telangana demo seed.

---

## 24. Conclusion

ParkEase demonstrates a layered web application for parking discovery and reservations. The frontend provides location filtering, facility and bay selection, checkout, a My Bookings view, and responsive styling. The Spring Boot backend implements JWT-based authentication, role-protected operations, availability checks, server-side pricing, reservation conflict validation, payment records, and administrative APIs. MySQL stores the core application entities.

The current user-facing payment workflow is a demo simulator and is explicitly labelled as such. A separate Razorpay TEST implementation exists in backend code, but it is not invoked by the current React checkout. Maintaining this distinction is essential for accurate demonstrations and academic evaluation. With the future work listed above, the project can be extended toward a production-ready parking management platform.

---

## 25. References

1. ParkEase source files in this project, especially `frontend/src/`, `backend/src/main/java/com/parkease/`, and `database/`.
2. React documentation: <https://react.dev/learn>
3. Vite documentation: <https://vite.dev/guide/>
4. Spring Boot documentation: <https://docs.spring.io/spring-boot/>
5. Spring Security documentation: <https://docs.spring.io/spring-security/reference/>
6. Spring Data JPA documentation: <https://docs.spring.io/spring-data/jpa/reference/>
7. MySQL Reference Manual: <https://dev.mysql.com/doc/>
8. Razorpay documentation for test mode and payments: <https://razorpay.com/docs/>
9. Jakarta Bean Validation specification and API documentation: <https://jakarta.ee/specifications/bean-validation/>

External references are listed for technology context; the feature descriptions above are based on the ParkEase source rather than on documentation for those external products.
