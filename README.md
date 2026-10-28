# Integrated Food Supply & Nutrition Management

A microservices-based system for managing food supply and nutrition programmes in institutions, communities, and public welfare schemes.

Built with Java 21, Spring Boot, Spring Cloud, and PostgreSQL.

---

## Table of Contents

1. [What This Project Does](#1-what-this-project-does)
2. [Why Microservices](#2-why-microservices)
3. [Architecture](#3-architecture)
4. [Services](#4-services)
5. [Technology Stack](#5-technology-stack)
6. [Prerequisites](#6-prerequisites)
7. [How to Run](#7-how-to-run)
8. [API Reference](#8-api-reference)
9. [Design Decisions](#9-design-decisions)
10. [Project Structure](#10-project-structure)

---

## 1. What This Project Does

### The Problem

Organisations that feed large numbers of people — government schools running mid-day meals, anganwadi centres, old-age homes, NGO food banks — have to manage many connected activities at the same time:

- Buying food from suppliers
- Storing it and tracking expiry dates
- Keeping records of who is eligible to receive food
- Giving out food and recording who got what
- Running nutrition programmes with meal plans
- Checking food quality and recording waste

In most places these activities are tracked in separate Excel sheets, paper registers, or not at all. Because nothing is connected, three problems keep happening:

1. **Stock runs out** without anyone noticing until it is too late
2. **Food expires and is wasted** because no one tracked the dates
3. **Distribution is uneven** — some people get too much, others get nothing

### The Solution

This system connects all of those activities into one platform. Food items, stock batches, beneficiaries, distributions, procurement orders, nutrition programmes, and quality inspections all live in one connected system, with a reporting layer on top that pulls everything together into a single dashboard.

### Where It Could Be Used

- Mid-Day Meal Scheme in government schools
- Anganwadi and ICDS child nutrition centres
- Old-age homes and orphanages
- NGO food banks
- Hospital and institutional canteens
- Small-scale Public Distribution System (PDS) operations

---

## 2. Why Microservices

This system is built as **ten separate applications** instead of one big application. Here is why.

### What a Microservice Is

Each major feature runs as its own independent Spring Boot application, on its own port, with its own code. They talk to each other over HTTP, the same way a browser talks to a website.

Think of it like a company with departments. Each department does one job well. They work independently but talk to each other when needed.

### Why Not One Big Application

A single large application (called a "monolith") would be simpler to start, but harder to live with:

| Problem with a monolith | How microservices help |
|---|---|
| One bug can crash the whole system | If one service fails, the others keep working |
| Everything must be deployed together | Each service can be updated on its own |
| The codebase gets huge and tangled | Each service stays small and focused |
| Cannot scale one busy part alone | Run extra copies of only the busy service |

### The Trade-Off (Being Honest)

Microservices are not automatically better. They cost you:

- More projects to manage (ten `pom.xml` files instead of one)
- More things to start and stop
- More memory used (each service is a separate Java process)
- Harder debugging when something goes wrong across services

For a system this size, a monolith would genuinely be easier. Microservices were chosen here because the goal was to build and understand a real distributed architecture, not just to ship the feature set the fastest way.

---

## 3. Architecture

### The Big Picture

```
                        ┌──────────────────────┐
                        │   Client / Postman   │
                        └──────────┬───────────┘
                                   │
                                   ▼
                        ┌──────────────────────┐
                        │     API Gateway      │
                        │      Port 8080       │
                        │  (single entry URL)  │
                        └──────────┬───────────┘
                                   │
         ┌────────────┬────────────┼────────────┬────────────┐
         ▼            ▼            ▼            ▼            ▼
  ┌───────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
  │ Food Item │ │Beneficiary│ │Inventory │ │Distribut.│ │  ...etc  │
  │   8081    │ │   8082    │ │   8083   │ │   8084   │ │          │
  └─────┬─────┘ └─────┬────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘
        │             │            │            │            │
        └─────────────┴────────────┴────────────┴────────────┘
                                   │
                         ┌─────────┴──────────┐
                         │                    │
                         ▼                    ▼
              ┌─────────────────┐   ┌──────────────────────┐
              │  Eureka Server  │   │     PostgreSQL       │
              │    Port 8761    │   │      Port 5432       │
              │ (service lookup)│   │ one database per     │
              └─────────────────┘   │ service (7 in total) │
                                    └──────────────────────┘
```

Each service owns its own database. No service can read another service's tables, even by accident.

```
food-item-service           →  food_item_db
beneficiary-service         →  beneficiary_db
inventory-service           →  inventory_db
distribution-service        →  distribution_db
procurement-service         →  procurement_db
nutrition-programme-service →  nutrition_programme_db
quality-wastage-service     →  quality_wastage_db
reporting-service           →  (no database — reads from the others over HTTP)
```

### How a Request Travels

Let us follow one request from start to finish.

**Request:** `GET http://localhost:8080/api/food-items`

**Step 1 — The client calls the Gateway.**
The client only knows one address: port 8080. It does not know that there are eight services behind it.

**Step 2 — The Gateway checks its routing rules.**
The Gateway sees the path starts with `/api/food-items`. Its configuration says this path belongs to `FOOD-ITEM-SERVICE`.

**Step 3 — The Gateway asks Eureka for the address.**
The Gateway does not have the address hardcoded. It asks Eureka: "Where is FOOD-ITEM-SERVICE running right now?" Eureka replies with the real address and port.

**Step 4 — The Gateway forwards the request.**
The request goes to `food-item-service`, which handles it normally.

**Step 5 — The response travels back.**
The service returns JSON, the Gateway passes it back to the client.

### How Reporting Works (The Interesting Part)

The reporting service is different from the others. It owns no data of its own. Its job is to call the other seven services, collect their data, and combine it into reports.

```
                  ┌──────────────────────┐
                  │  Reporting Service   │
                  │      Port 8088       │
                  └──────────┬───────────┘
                             │
        ┌────────┬───────────┼───────────┬────────┐
        ▼        ▼           ▼           ▼        ▼
   Food Item  Benefic.  Inventory  Distribut.  ...etc
        │        │           │           │        │
        └────────┴───────────┴───────────┴────────┘
                             │
                   combines everything into
                      one dashboard report
```

**Why this is useful:** No single service can answer a question like "How much rice did we buy, how much did we give out, and how much was wasted?" because each piece of that answer lives in a different service. The reporting service is the only place where those pieces come together.

### What Happens When a Service Goes Down

This is handled on purpose. If one service is down, the dashboard does **not** fail. It returns everything it could fetch, and clearly marks what is missing.

Example response when `inventory-service` is offline:

```json
{
  "metadata": {
    "generatedAt": "2026-10-25T12:13:04",
    "unavailableServices": ["inventory-service"],
    "complete": false
  },
  "stock": null,
  "beneficiaries": { "total": 120, "active": 115, "eligible": 98 },
  "distributions": { "total": 340, "delivered": 310 }
}
```

Notice three things:

1. The HTTP status is still **200 OK** — the request succeeded
2. `stock` is **null**, not zero — this means "we could not fetch it", not "there is no stock"
3. `unavailableServices` tells you exactly which service was down

The difference between null and zero matters a lot. A dashboard showing "Total Stock: 0" when the service was simply offline would cause real panic.

---

## 4. Services

### Domain Services (these hold data)

| Port | Service | What It Manages |
|---|---|---|
| 8081 | `food-item-service` | Food items, nutrition values, categories, shelf life |
| 8082 | `beneficiary-service` | Beneficiary profiles, eligibility, calorie needs |
| 8083 | `inventory-service` | Stock batches, quantities, expiry dates, stock status |
| 8084 | `distribution-service` | Food distribution records and their lifecycle |
| 8085 | `procurement-service` | Purchase orders, suppliers, costs, delivery tracking |
| 8086 | `nutrition-programme-service` | Nutrition programmes and beneficiary enrollments |
| 8087 | `quality-wastage-service` | Quality inspections and wastage records |
| 8088 | `reporting-service` | Reports built from all the other services |

### Infrastructure Services (these hold no business data)

| Port | Service | What It Does |
|---|---|---|
| 8080 | `api-gateway` | Single entry point, routes requests to the right service |
| 8761 | `eureka-server` | Service registry — keeps track of where each service is |

### Detailed Service Descriptions

#### `food-item-service` (Port 8081)

Stores the master list of all food items. This is reference data that other services point to.

**Key features:**
- Food categories are enums (`GRAIN`, `PULSE`, `VEGETABLE`, etc.) so no typos can creep in
- Nutrition is stored as separate numbers (calories, protein, carbs, fat) instead of free text, so it can actually be calculated with
- Prevents duplicate food items with the same name
- Soft delete — items are marked inactive instead of being erased, so old records that reference them stay valid

#### `beneficiary-service` (Port 8082)

Stores people who receive food, along with their eligibility status.

**Key features:**
- Beneficiary categories: `CHILD`, `PREGNANT_WOMAN`, `LACTATING_MOTHER`, `ELDERLY`, `DISABLED`, `GENERAL`
- Eligibility is a four-state workflow, not a simple yes/no: `PENDING_VERIFICATION`, `ELIGIBLE`, `INELIGIBLE`, `SUSPENDED`
- If daily calorie need is not given, the system works it out from the category (a child needs about 1400 kcal, a lactating mother about 2700)
- New registrations always start as `PENDING_VERIFICATION` — nobody can declare themselves eligible

#### `inventory-service` (Port 8083)

Tracks physical stock in batches.

**Key features:**
- Stock status is **calculated by the system**, never set by hand. The rules run in this order:
  1. Quantity is zero → `DEPLETED`
  2. Past the expiry date → `EXPIRED`
  3. Below minimum level → `LOW_STOCK`
  4. Otherwise → `AVAILABLE`
- Stock is changed by adjustment (`+20` received, `-5` distributed), not by replacing the whole record
- You cannot take out more than is available — the system rejects it with a clear message
- `QUARANTINED` is the one status a human sets manually, for holding suspect stock

#### `distribution-service` (Port 8084)

Records food given to beneficiaries.

**Key features:**
- Status follows a strict path that cannot be skipped:

```
PLANNED ──→ DISPATCHED ──→ DELIVERED  (finished)
   │              │
   │              └──────→ FAILED ──→ PLANNED  (retry)
   │
   └──────→ CANCELLED  (finished)
```

- You cannot jump straight from `PLANNED` to `DELIVERED` — food cannot be delivered before it leaves the warehouse
- Once a record is `DELIVERED` or `CANCELLED`, it cannot be edited. History should not be rewritten
- The delivery date is stamped automatically when the status becomes `DELIVERED`
- Both planned date and actual date are stored, so delays can be measured

#### `procurement-service` (Port 8085)

Manages buying food from suppliers.

**Key features:**
- Status path: `REQUESTED` → `APPROVED` → `ORDERED` → `DELIVERED`, with `CANCELLED` possible along the way
- Total cost is calculated by the server (`quantity × unitPrice`), never trusted from the request
- Records who approved each purchase
- Flags overdue orders — ordered but past the expected delivery date

#### `nutrition-programme-service` (Port 8086)

Manages nutrition programmes and who is enrolled in them. This service holds **two** entities.

**Why two entities:** One programme has many beneficiaries, and one beneficiary can join many programmes. A single table cannot store that. So enrollment is its own entity linking the two — which also lets us store when someone joined, their status, and when they left.

**Key features:**
- A beneficiary cannot be enrolled twice in the same programme (enforced in the database)
- A programme with a capacity of 200 genuinely refuses the 201st enrollment
- You cannot enroll into a programme that is `COMPLETED` or `CANCELLED`
- Exit date is stamped automatically when someone completes or withdraws

#### `quality-wastage-service` (Port 8087)

Records food quality checks and the waste that follows. Also holds two entities.

**Why two entities:** These are two steps of one process. An inspection finds a problem; a wastage record logs what was thrown away and what was done about it.

**Key features:**
- You cannot record wastage against an inspection that `PASSED`
- Only one wastage record per inspection
- Quantity wasted cannot be more than quantity inspected
- Wastage date cannot be before the inspection date
- Inspections that failed but have no wastage recorded yet show up in a "pending action" list

#### `reporting-service` (Port 8088)

Builds reports by calling the other seven services. It has **no database of its own**.

**Reports available:**

| Report | What It Shows |
|---|---|
| Dashboard | A summary of everything, from all seven services |
| Stock Alerts | Low stock, expiring soon, expired — sorted by severity |
| Wastage Summary | Totals, breakdown by reason, top five wasted items |
| Beneficiary Report | Counts by category, eligibility, location; total calorie demand |
| Food Item Report | Per item: stock, procured, distributed, wasted, wastage percentage |

---

## 5. Technology Stack

| Layer | Technology | Why |
|---|---|---|
| Language | Java 21 | Latest long-term-support version |
| Framework | Spring Boot 4.1.x | Standard for Java backend services |
| Microservices | Spring Cloud 2025.1.4 | Service discovery and gateway |
| Service Registry | Netflix Eureka | Services find each other by name |
| API Gateway | Spring Cloud Gateway (Reactive) | Single entry point, routing |
| Database | PostgreSQL 16+ | Reliable open-source relational database |
| Data Access | Spring Data JPA / Hibernate | Java objects mapped to database tables |
| Validation | Jakarta Bean Validation | Rejects bad input before it is saved |
| Boilerplate | Lombok | Removes repetitive getter/setter code |
| Build | Maven | Dependency management and builds |
| Testing | Postman | Manual API testing |

---

## 6. Prerequisites

Install these before running the project.

### Java 21

Check if you already have it:

```bash
java -version
```

You should see something starting with `21`. If not, download JDK 21 from [Adoptium](https://adoptium.net/) and install it.

### PostgreSQL 16 or higher

Download from [postgresql.org/download](https://www.postgresql.org/download/). During installation:

- Remember the password you set for the `postgres` user — you will need it
- Install pgAdmin as well (it comes bundled) — it makes database work much easier

Check it is running:

```bash
psql --version
```

### Maven

Each project includes a Maven wrapper (`mvnw`), so you do not strictly need Maven installed. But if you want it:

```bash
mvn -version
```

### An IDE

IntelliJ IDEA Community Edition (free) is recommended. Eclipse or VS Code with Java extensions also work.

### Postman

Download from [postman.com/downloads](https://www.postman.com/downloads/) for testing the APIs.

---

## 7. How to Run

### Step 1 — Create the Databases

Each service needs its own database. Open **pgAdmin**, right-click on any database under your PostgreSQL server, choose **Query Tool**, and run:

```sql
CREATE DATABASE food_item_db;
CREATE DATABASE beneficiary_db;
CREATE DATABASE inventory_db;
CREATE DATABASE distribution_db;
CREATE DATABASE procurement_db;
CREATE DATABASE nutrition_programme_db;
CREATE DATABASE quality_wastage_db;
```

Press **F5** to run. Then right-click **Databases** → **Refresh** to see all seven.

**Or using the terminal:**

```bash
psql -U postgres -p 5432
```

Then paste the same seven `CREATE DATABASE` statements, and type `\q` to exit.

**If you have more than one PostgreSQL version installed,** make sure you create these on the one running on port **5432** — that is the port the services connect to. Check a server's port in pgAdmin by right-clicking it → **Properties** → **Connection**.

### Step 2 — Check the Connection Settings

Each of the seven data-owning services has a file at:

```
<service-name>/src/main/resources/application.properties
```

Two things to check in each one.

**The database name** must match the service:

```properties
# food-item-service
spring.datasource.url=jdbc:postgresql://localhost:5432/food_item_db

# beneficiary-service
spring.datasource.url=jdbc:postgresql://localhost:5432/beneficiary_db

# inventory-service
spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db

# distribution-service
spring.datasource.url=jdbc:postgresql://localhost:5432/distribution_db

# procurement-service
spring.datasource.url=jdbc:postgresql://localhost:5432/procurement_db

# nutrition-programme-service
spring.datasource.url=jdbc:postgresql://localhost:5432/nutrition_programme_db

# quality-wastage-service
spring.datasource.url=jdbc:postgresql://localhost:5432/quality_wastage_db
```

**The password** must match your PostgreSQL password:

```properties
spring.datasource.password=your_actual_password_here
```

`reporting-service`, `api-gateway`, and `eureka-server` do not use a database, so they need no change here.

### Step 3 — Start the Services in Order

**The order matters.** Eureka must start first, because every other service tries to register with it on startup.

#### 3.1 — Start Eureka Server first

```bash
cd eureka-server
./mvnw spring-boot:run
```

On Windows:

```bash
cd eureka-server
mvnw.cmd spring-boot:run
```

Wait until you see:

```
Started EurekaServerApplication in X seconds
```

Then open `http://localhost:8761` in a browser. You should see the Eureka dashboard with "No instances available" — that is correct for now.

#### 3.2 — Start the eight domain services

Open a **separate terminal** for each one. They can be started in any order among themselves.

```bash
cd food-item-service          && ./mvnw spring-boot:run
cd beneficiary-service        && ./mvnw spring-boot:run
cd inventory-service          && ./mvnw spring-boot:run
cd distribution-service       && ./mvnw spring-boot:run
cd procurement-service        && ./mvnw spring-boot:run
cd nutrition-programme-service && ./mvnw spring-boot:run
cd quality-wastage-service    && ./mvnw spring-boot:run
cd reporting-service          && ./mvnw spring-boot:run
```

**If you are using IntelliJ:** open each service folder as a separate project window and click the green Run button on the `...Application` class. This is usually easier than eight terminals.

The first time each service starts, Hibernate will create its tables automatically. You can check in pgAdmin under `food_supply_db` → Schemas → public → Tables.

#### 3.3 — Start the API Gateway last

```bash
cd api-gateway
./mvnw spring-boot:run
```

### Step 4 — Check Everything Registered

Refresh `http://localhost:8761`. You should see all nine applications listed with status **UP**:

```
API-GATEWAY                   UP (1)
BENEFICIARY-SERVICE           UP (1)
DISTRIBUTION-SERVICE          UP (1)
FOOD-ITEM-SERVICE             UP (1)
INVENTORY-SERVICE             UP (1)
NUTRITION-PROGRAMME-SERVICE   UP (1)
PROCUREMENT-SERVICE           UP (1)
QUALITY-WASTAGE-SERVICE       UP (1)
REPORTING-SERVICE             UP (1)
```

If a service is missing, check its terminal for errors.

The address next to each service should be an **IP address**, like `192.168.1.5:8081`, not a hostname. This is set by one line in each service's properties file:

```properties
eureka.instance.prefer-ip-address=true
```

Without it, Windows may register services under a hostname like `Bhaskar.mshome.net` — which happens when Docker Desktop, WSL, or Hyper-V is running. That name cannot be resolved by DNS, so the Gateway fails with a 500 error when it tries to forward a request. Using the IP address avoids the problem entirely.

### Step 5 — Test It

Open Postman and send this request:

```
GET http://localhost:8080/api/food-items
```

You should get back `[]` — an empty list, because there is no data yet. That empty list is a success: it means the Gateway found the service through Eureka and got a reply.

Now add a food item:

```
POST http://localhost:8080/api/food-items
Content-Type: application/json
```

```json
{
  "name": "Rice",
  "category": "GRAIN",
  "unitOfMeasure": "KG",
  "caloriesPerUnit": 130.0,
  "proteinGrams": 2.7,
  "carbohydratesGrams": 28.0,
  "fatGrams": 0.3,
  "recommendedQuantity": 0.5,
  "shelfLifeDays": 365,
  "storageInstructions": "Store in a cool, dry place"
}
```

You should get back `201 Created` with the saved item, including a generated `id`.

### Common Problems

| Problem | Cause | Fix |
|---|---|---|
| `Port 8081 already in use` | The service is already running | Stop the old one, or find and kill the process using that port |
| `Failed to configure a DataSource` | Wrong database password or PostgreSQL not running | Check the password in `application.properties` and that PostgreSQL is started |
| Service does not appear in Eureka | Eureka was not running when the service started | Start Eureka first, then restart the service |
| Gateway returns `503 Service Unavailable` | The target service is not running or not registered | Check Eureka dashboard to see if it is UP |
| `No instances available` | Service name mismatch | Check `spring.application.name` matches the Gateway route |
| `UnknownHostException: Failed to resolve '<name>.mshome.net'` | Docker/WSL/Hyper-V changed the machine hostname | Add `eureka.instance.prefer-ip-address=true` to every service and restart |
| Tables created in the wrong database | The service's `spring.datasource.url` points at the wrong database | Fix the URL, drop the wrongly created tables, restart |

---

## 8. API Reference

All requests go through the Gateway at `http://localhost:8080`.

### Food Items

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/food-items` | Get all food items |
| GET | `/api/food-items/active` | Get only active items |
| GET | `/api/food-items/{id}` | Get one item |
| GET | `/api/food-items/category/{category}` | Filter by category |
| POST | `/api/food-items` | Create an item |
| PUT | `/api/food-items/{id}` | Update an item |
| PATCH | `/api/food-items/{id}/deactivate` | Soft delete |
| DELETE | `/api/food-items/{id}` | Permanent delete |

**Category values:** `GRAIN`, `PULSE`, `VEGETABLE`, `FRUIT`, `DAIRY`, `PROTEIN`, `OIL`, `SPICE`, `BEVERAGE`, `OTHER`

**Unit values:** `KG`, `GRAM`, `LITRE`, `MILLILITRE`, `PIECE`, `PACKET`, `DOZEN`

### Beneficiaries

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/beneficiaries` | Get all |
| GET | `/api/beneficiaries/active` | Get active only |
| GET | `/api/beneficiaries/{id}` | Get one |
| GET | `/api/beneficiaries/category/{category}` | Filter by category |
| GET | `/api/beneficiaries/eligibility/{status}` | Filter by eligibility |
| GET | `/api/beneficiaries/location/{location}` | Filter by location |
| POST | `/api/beneficiaries` | Register a beneficiary |
| PUT | `/api/beneficiaries/{id}` | Update |
| PATCH | `/api/beneficiaries/{id}/eligibility/{status}` | Change eligibility |
| PATCH | `/api/beneficiaries/{id}/deactivate` | Soft delete |

**Category values:** `CHILD`, `PREGNANT_WOMAN`, `LACTATING_MOTHER`, `ELDERLY`, `DISABLED`, `GENERAL`

**Eligibility values:** `PENDING_VERIFICATION`, `ELIGIBLE`, `INELIGIBLE`, `SUSPENDED`

**Example request body:**

```json
{
  "name": "Priya Sharma",
  "age": 7,
  "gender": "FEMALE",
  "contactNumber": "9876543210",
  "address": "12 Gandhi Street",
  "location": "Vellore",
  "familySize": 4,
  "incomeGroup": "BPL",
  "category": "CHILD",
  "dietaryRestrictions": "No nuts"
}
```

Note that `dailyCalorieRequirement`, `eligibilityStatus`, and `registrationDate` are not sent — the system fills them in automatically.

### Inventory

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inventory` | Get all stock batches |
| GET | `/api/inventory/{id}` | Get one batch |
| GET | `/api/inventory/status/{status}` | Filter by stock status |
| GET | `/api/inventory/low-stock` | Batches below minimum level |
| GET | `/api/inventory/expired` | Expired batches |
| GET | `/api/inventory/expiring-soon?days=30` | Expiring within N days |
| GET | `/api/inventory/food-item/{id}/total-available` | Total available for one item |
| POST | `/api/inventory` | Add a stock batch |
| PATCH | `/api/inventory/{id}/adjust?adjustment=-5` | Add or remove stock |
| PATCH | `/api/inventory/{id}/quarantine` | Hold suspect stock |
| PATCH | `/api/inventory/{id}/release-quarantine` | Release from hold |

**Status values:** `AVAILABLE`, `LOW_STOCK`, `EXPIRED`, `DEPLETED`, `QUARANTINED`

### Distributions

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/distributions` | Get all |
| GET | `/api/distributions/status/{status}` | Filter by status |
| GET | `/api/distributions/beneficiary/{id}` | All distributions to one person |
| GET | `/api/distributions/centre/{centre}` | Filter by distribution centre |
| GET | `/api/distributions/date-range?startDate=2026-10-01&endDate=2026-10-31` | Filter by date |
| POST | `/api/distributions` | Plan a distribution |
| PATCH | `/api/distributions/{id}/status/{newStatus}?actor=Name` | Move to next status |

**Status values:** `PLANNED`, `DISPATCHED`, `DELIVERED`, `CANCELLED`, `FAILED`

### Procurements

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/procurements` | Get all |
| GET | `/api/procurements/status/{status}` | Filter by status |
| GET | `/api/procurements/supplier/{name}` | Filter by supplier |
| GET | `/api/procurements/overdue` | Orders past expected delivery |
| GET | `/api/procurements/total-cost` | Total spent on delivered orders |
| POST | `/api/procurements` | Create a purchase request |
| PATCH | `/api/procurements/{id}/status/{newStatus}?actor=Name` | Move to next status |

**Status values:** `REQUESTED`, `APPROVED`, `ORDERED`, `DELIVERED`, `CANCELLED`

### Nutrition Programmes

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/programmes` | Get all programmes |
| GET | `/api/programmes/status/{status}` | Filter by status |
| POST | `/api/programmes` | Create a programme |
| PATCH | `/api/programmes/{id}/status/{newStatus}` | Change status |
| GET | `/api/enrollments` | Get all enrollments |
| GET | `/api/enrollments/programme/{id}` | Who is in this programme |
| GET | `/api/enrollments/beneficiary/{id}` | Which programmes this person is in |
| GET | `/api/enrollments/programme/{id}/stats` | Enrollment counts |
| POST | `/api/enrollments` | Enroll a beneficiary |
| PATCH | `/api/enrollments/{id}/status/{newStatus}` | Change enrollment status |

**Programme status:** `PLANNED`, `ACTIVE`, `COMPLETED`, `CANCELLED`
**Enrollment status:** `ENROLLED`, `ACTIVE`, `COMPLETED`, `WITHDRAWN`

### Quality and Wastage

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inspections` | Get all inspections |
| GET | `/api/inspections/result/{result}` | Filter by result |
| GET | `/api/inspections/pending-wastage` | Failed inspections with no wastage logged |
| POST | `/api/inspections` | Record an inspection |
| GET | `/api/wastage-records` | Get all wastage records |
| GET | `/api/wastage-records/summary` | Total quantity and value wasted |
| GET | `/api/wastage-records/summary/by-reason` | Breakdown by reason |
| POST | `/api/wastage-records` | Record wastage |

**Inspection results:** `PASSED`, `FAILED`, `EXPIRED`, `DAMAGED`
**Wastage reasons:** `EXPIRED`, `DAMAGED`, `CONTAMINATED`, `OTHER`

### Reports

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports/dashboard` | Full system summary |
| GET | `/api/reports/stock-alerts?expiryWarningDays=30` | Stock needing attention |
| GET | `/api/reports/wastage-summary` | Wastage analysis |
| GET | `/api/reports/beneficiary-report` | Beneficiary statistics |
| GET | `/api/reports/food-item-report` | Per-item metrics across all services |

### Error Responses

All services return errors in the same format.

**Validation failure (400):**

```json
{
  "timestamp": "2026-10-25T12:00:00",
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": {
    "name": "Food item name is required",
    "quantity": "Quantity must be greater than zero"
  }
}
```

**Business rule violation (400):**

```json
{
  "timestamp": "2026-10-25T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Insufficient stock. Available: 5.0, requested reduction: 100.0"
}
```

**Not found (404):** empty body.

---

## 9. Design Decisions

These are choices that were made on purpose, with reasons.

### One Database Per Service

**What was done:** Each of the seven data-owning services has its own PostgreSQL database. No service can read another service's tables.

**How this evolved:** The project started with a single shared database, because that was simpler while the services were still being built. Once all the services were working and the architecture was stable, it was split into seven separate databases.

**Why the split was worth doing:**

| Shared database | Database per service |
|---|---|
| Nothing stops a service querying another's tables | The boundary is physically enforced |
| One schema shared by eight services gets tangled | Each service owns its schema completely |
| Changing one table can break another service | Services can change their schema freely |
| One database failure affects everything | Failures are contained |

The real benefit is that the separation is no longer a matter of discipline. Before the split, nothing prevented a developer from writing a query that joined across service boundaries — it would have worked, and it would have quietly coupled two services together. Now it is impossible.

**What made the split easy:** No code had to change. Not one line. That was possible because of two earlier decisions:

1. Services reference each other by plain ID (`Long foodItemId`), not by JPA object relationships
2. No service ever queried another service's tables

Those choices looked like extra work at the time. They are what made this migration a configuration change instead of a rewrite.

**The honest cost:** Seven databases to create and back up instead of one, and no way to run a single SQL query across all the data. For a system this size that is a real inconvenience — but it is the correct trade for a microservices architecture.

### Services Reference Each Other by ID, Not by Object

**What was done:** `Inventory` stores `foodItemId` as a plain `Long`, not a `FoodItem` object.

**Why:** `FoodItem` lives in a completely different application. There is no shared Java code between services, so there is no `FoodItem` class to reference. If inventory needs food item details, it makes an HTTP call.

This keeps services loosely connected. One service can change its internal model without breaking the others.

### Enums Instead of Free Text for Status Fields

**What was done:** Status fields use Java enums (`AVAILABLE`, `DELIVERED`, `REQUESTED`), stored in the database as text.

**Why:** Free text allows typos — "delivered", "Delivered", "DELIVERD" would all be accepted and would all break filtering later. Enums make invalid values impossible to save. Hibernate also adds a database-level `CHECK` constraint, so even direct database edits cannot insert a bad value.

**One exception:** The reporting service reads status fields as plain `String`, not enums. This is on purpose — it does not have access to the other services' enum classes, and reading them as text means a new status value added elsewhere will not crash reporting.

### Calculated Fields Instead of Trusted Input

**What was done:** Some values are always worked out by the server:

- Inventory status comes from quantity, expiry date, and minimum level
- Procurement total cost comes from quantity times unit price
- Beneficiary calorie requirement comes from category, if not provided

**Why:** If the client could set these directly, the data could become contradictory — stock with quantity zero but marked `AVAILABLE`, or a total cost that does not match the quantity. Calculating them makes those contradictions impossible.

### State Machines for Workflow Status

**What was done:** Distribution, procurement, programme, and enrollment statuses can only move along allowed paths.

**Why:** Without this, a record could jump from `PLANNED` straight to `DELIVERED` — meaning food was marked delivered without ever leaving the warehouse. Or a `DELIVERED` record could be moved back to `PLANNED`, rewriting history.

Each service defines its allowed moves explicitly, and rejects anything else with a message saying what is allowed instead.

### Completed Records Cannot Be Edited

**What was done:** Once a distribution is `DELIVERED` or `CANCELLED`, updates are refused.

**Why:** These are historical facts. A delivery that happened, happened. Allowing edits would let someone quietly change what was given out and to whom, which defeats the point of keeping records.

### Graceful Degradation in Reporting

**What was done:** The dashboard catches failures from each service separately, returns `null` for that section, and lists the service in `unavailableServices`.

**Why:** Without this, one dead service would make the whole dashboard fail — losing the data from six healthy services for no good reason. Partial information is more useful than none, as long as it is clearly marked as partial.

### Records for Outbound DTOs

**What was done:** The reporting service's response objects are Java `record` types, not classes.

**Why:** A report is a snapshot of computed facts. Records are immutable — once built, they cannot be changed. That is exactly the right property for report data. They are also far shorter to write than an equivalent class.

Entities stay as normal classes, because JPA requires a no-argument constructor and setters.

### Soft Delete for Reference Data

**What was done:** Food items and beneficiaries have an `isActive` flag. "Deleting" sets it to false.

**Why:** Old distribution and inventory records point to food items by ID. If a food item were truly deleted, those records would reference something that no longer exists. Marking it inactive hides it from new use while keeping history intact.

### Global Exception Handling

**What was done:** Every service has a `GlobalExceptionHandler` that turns exceptions into clean, consistent JSON.

**Why:** Without it, a validation failure returns Spring's default error format, and a business rule violation would surface as a confusing 500 Internal Server Error — wrongly suggesting a server bug rather than a client mistake. Consistent error shapes also mean any client can parse them the same way.

### Eureka for Service Discovery

**What was done:** Services register with Eureka and find each other by name.

**Why:** Hardcoded addresses like `http://localhost:8083` break as soon as anything moves — a different server, a different port, a container with a dynamic IP. Service names stay stable.

**Honest note:** On a single machine where all ports are fixed, Eureka adds no functional benefit over hardcoded URLs. It was included because it is the correct pattern at scale, and because the API Gateway uses it for routing.

### Registering With Eureka by IP Address

**What was done:** Every service sets `eureka.instance.prefer-ip-address=true`.

**Why:** By default, services register under the machine's hostname. On Windows, that hostname changes when Docker Desktop, WSL, or Hyper-V is running — it becomes something like `Bhaskar.mshome.net`. That name exists only inside Microsoft's virtual network and cannot be resolved by DNS, so the Gateway fails to forward any request.

Registering by IP address removes the DNS lookup entirely. This is also what production systems do, because in cloud and container environments hostnames are unpredictable and often unresolvable.

---

## 10. Project Structure

```
Integrated Food Supply & Nutrition Management/
├── eureka-server/              Service registry (8761)
├── api-gateway/                Entry point and routing (8080)
├── food-item-service/          (8081)
├── beneficiary-service/        (8082)
├── inventory-service/          (8083)
├── distribution-service/       (8084)
├── procurement-service/        (8085)
├── nutrition-programme-service/ (8086)
├── quality-wastage-service/    (8087)
└── reporting-service/          (8088)
```

### Inside a Domain Service

Every domain service follows the same layout:

```
service-name/
└── src/main/java/com/foodlink/service_name/
    ├── ServiceNameApplication.java   Starts the application
    ├── entity/                       Database tables as Java classes
    ├── repository/                   Database access (interfaces)
    ├── service/                      Business rules
    ├── controller/                   HTTP endpoints
    └── exception/                    Error handling
```

**How a request flows through the layers:**

```
HTTP Request
     ↓
Controller   receives the request, checks input is valid
     ↓
Service      applies business rules
     ↓
Repository   reads from or writes to the database
     ↓
Database
     ↓
(response travels back up the same path)
```

**Why separate layers:**

- The controller only deals with HTTP. It does not know about the database
- The service only deals with rules. It does not know about HTTP
- The repository only deals with data. It does not know about rules

If you change the database, only the repository layer changes. If you change the API, only the controller changes.

### Inside the Reporting Service

This one is different, because it has no database:

```
reporting-service/
└── src/main/java/com/foodlink/reporting_service/
    ├── client/        Classes that call the other services over HTTP
    ├── config/        RestClient setup with timeouts
    ├── dto/           Report shapes this service returns
    │   └── external/  Shapes of data received from other services
    ├── service/       Combines data into reports
    ├── controller/    HTTP endpoints
    └── exception/     Error handling
```

The `client` package replaces what `repository` does in other services. Instead of reading from a database, it reads from other services.

---

## Current Status

**Working:**
- Eight domain services with full CRUD, validation, and business rules
- One database per service, with no shared tables
- Cross-service reporting with graceful degradation
- Service discovery with Eureka
- API Gateway routing all services through one port

**Not yet built:**
- Authentication and authorisation (the API is currently open)
- Docker and Docker Compose
- A web frontend
- Automated tests
- Database migrations (Hibernate currently creates tables automatically, which is not safe for production)
