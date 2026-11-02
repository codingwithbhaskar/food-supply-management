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
7. [How to Run With Docker](#7-how-to-run-with-docker)
8. [How to Run Without Docker](#8-how-to-run-without-docker)
9. [API Reference](#9-api-reference)
10. [Design Decisions](#10-design-decisions)
11. [Project Structure](#11-project-structure)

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

### The Circuit Breaker

Returning a useful answer is only half the problem. The other half is **how long it takes**.

Without a circuit breaker, every dashboard request still tries the dead service, waits out the connection timeout, retries, waits again, and only then gives up. The response is correct but slow, and meanwhile the system keeps hammering a service it already knows is down.

`reporting-service` keeps a separate circuit breaker for each of the seven services it calls. Measured on this project with `inventory-service` stopped:

| State | Dashboard response time |
|---|---|
| All services healthy | **0.43 s** |
| `inventory-service` down, circuit CLOSED | **9.83 s** |
| `inventory-service` down, circuit OPEN | **0.28 s** |

Same response body in all three cases. The open circuit is marginally faster than the healthy baseline, because it makes six calls instead of seven.

A breaker moves through three states:

- **CLOSED** — normal. Calls pass through and results are recorded. (The naming trips everyone up: a closed circuit conducts, like a closed switch.)
- **OPEN** — too many recent calls failed. Every call is rejected instantly without being attempted.
- **HALF_OPEN** — after a wait, three test calls are allowed through. If they succeed the breaker closes; if they fail it opens again.

Seven separate breakers, not one shared breaker. If `inventory-service` dies, calls to the other six keep flowing normally. A single shared breaker would open on inventory's failures and cut off six perfectly healthy services — the most common way this pattern gets implemented wrongly.

You can watch all of this live:

```bash
docker exec foodlink-reporting curl -s http://localhost:9088/actuator/circuitbreakers
```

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
| Containers | Docker | Packaging each service into an image that runs anywhere |
| Orchestration | Docker Compose | Starting all eleven containers together on one network |
| Health & Monitoring | Spring Boot Actuator | Reports whether a service can actually serve requests |
| Fault Tolerance | Resilience4j | Circuit breakers and retries around cross-service calls |
| Database Migrations | Flyway | The schema is version-controlled SQL, not inferred by Hibernate |
| API Documentation | springdoc-openapi | Swagger UI generated from the controllers, so it cannot go stale |

---

## 6. Prerequisites

There are two ways to run this project, and they need different things installed.

**If you use Docker (Section 7, recommended):** you need only Docker Desktop. Java, PostgreSQL and Maven are not required on your machine — Docker brings its own copies inside the containers.

**If you run it directly (Section 8):** you need Java 21, PostgreSQL, and an IDE.

Postman is useful either way, for testing the APIs.

### Docker Desktop

Download from [docker.com](https://www.docker.com/products/docker-desktop/). On Windows it will offer to enable WSL 2 during installation — accept it.

Check it works:

```bash
docker --version
docker compose version
```

Docker Desktop must be **running** (the whale icon in your system tray) before any `docker` command will work.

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

## 7. How to Run With Docker

This is the easiest way. One command starts everything: PostgreSQL, all seven databases, Eureka, the Gateway and all eight services — eleven containers in total.

You do not need Java, Maven or PostgreSQL installed. Docker brings its own copies inside the containers.

### Step 1 — Set the Database Password

Open `docker-compose.yml` in the project root and find this line:

```yaml
      POSTGRES_PASSWORD: PUT_YOUR_PASSWORD_HERE
```

Replace it with any password you like — `postgres` is fine for local work.

Then make sure the **same** password appears in all seven data services' `application.properties`:

```properties
spring.datasource.password=<the same password>
```

If these two do not match, every data service will start and then fail with `password authentication failed for user "postgres"`.

### Step 2 — Free the Ports

Docker needs ports **8080**, **8081–8088** and **8761** on your machine. If you have any of the services running in your IDE, stop them first.

On Windows, check with PowerShell:

```powershell
Get-NetTCPConnection -State Listen -LocalPort 8080,8081,8082,8083,8084,8085,8086,8087,8088,8761 -ErrorAction SilentlyContinue
```

**Empty output is what you want.** Any rows mean something is still running on those ports.

Your own PostgreSQL installation can keep running. The container maps to host port **5434**, not 5432, so there is no clash.

### Step 3 — Build and Start

```bash
cd "Integrated Food Supply & Nutrition Management"
docker compose up -d --build
```

- `--build` builds the ten images from the Dockerfiles in each service folder
- `-d` means detached — it runs in the background and gives your prompt back

**The first build takes 20–30 minutes.** Each service downloads its own copy of every dependency, because each one builds in its own isolated container. Later runs take seconds, since Docker reuses the layers it already has.

Watch it start:

```bash
docker compose logs -f
```

`Ctrl+C` stops watching. It does **not** stop the containers.

### Step 4 — Check It Worked

```bash
docker compose ps
```

Eleven containers, all `running`, with `postgres` showing `(healthy)`.

Check the seven databases exist:

```bash
docker exec foodlink-postgres psql -U postgres -c "\l"
```

Open the Eureka dashboard at **http://localhost:8761**. Nine applications should be registered — the Gateway, reporting, and the seven data services.

Then test the whole system in Postman:

```
GET http://localhost:8080/api/reports/dashboard
```

You should get `"complete": true` with zeros everywhere. The zeros are correct — the databases are brand new. Add records using the requests in Section 9 and the numbers will fill in.

That one response travels through every part of the system: Postman to the Gateway container, a Eureka lookup, seven service containers, seven separate databases in the PostgreSQL container, and back.

### Everyday Commands

| Command | What it does |
|---|---|
| `docker compose up -d` | Start everything in the background |
| `docker compose ps` | Show what is running |
| `docker compose logs -f` | Watch all logs live |
| `docker compose logs -f food-item-service` | Watch one service's logs |
| `docker compose restart food-item-service` | Restart one service |
| `docker compose stop` | Stop everything, keep containers and data |
| `docker compose down` | Stop and remove the containers, keep the data |
| `docker compose down -v` | Stop, remove containers, **and delete all data** |
| `docker compose up -d --build <service>` | Rebuild and restart one service after a code change |

### After You Change Code

A container runs the code that was compiled into its image. Editing a Java file changes nothing in a running container. Rebuild that one service:

```bash
docker compose up -d --build food-item-service
```

This is fast, usually under a minute, because the dependency download layer is cached and only your source is recompiled.

### How the Containers Find Each Other

This is the part that confuses people most, so it is worth explaining properly.

Inside a container, `localhost` means **that container itself** — not your computer. So `localhost:5432` would make a service look for PostgreSQL inside its own container, where there is none.

Docker Compose solves this by creating a private network and running a small DNS server on it. Every service name in `docker-compose.yml` becomes a working hostname:

| Outside Docker | Inside Docker |
|---|---|
| `localhost:5432` | `postgres:5432` |
| `localhost:8761` | `eureka-server:8761` |

These addresses are supplied as **environment variables** in `docker-compose.yml`:

```yaml
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/food_item_db
      EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://eureka-server:8761/eureka/
```

Spring Boot converts `SPRING_DATASOURCE_URL` into `spring.datasource.url` automatically, and an environment variable always beats a properties file.

This is why **the properties files still say `localhost` and are never edited for Docker**. Running from the IDE keeps working exactly as before; running in Docker uses the container names instead. One codebase, two working modes, nothing to switch back and forth.

### Startup Order

A service cannot start before its database is ready. The compose file handles this:

```yaml
    depends_on:
      postgres:
        condition: service_healthy
```

PostgreSQL has a health check that runs `pg_isready` every ten seconds. The seven data services wait until it passes. Without this they would start too early, fail to connect, and crash in a loop — producing a confusing pile of logs where the real cause is buried.

Eureka is deliberately left on `condition: service_started`, not `service_healthy`. A service that cannot reach Eureka logs a warning and retries on its next heartbeat, so it catches up on its own. Waiting for Eureka to be fully healthy would add roughly ninety seconds to every startup in exchange for a guarantee the retry logic already provides.

Those two cases look nearly identical in YAML and behave completely differently. A service genuinely cannot function without its database and will crash-loop; it can function perfectly well while the registry is briefly absent.

### Health Checks

Every service carries a `HEALTHCHECK` in its own Dockerfile:

```dockerfile
HEALTHCHECK --interval=15s --timeout=3s --start-period=60s --retries=5 \
    CMD curl -fsS http://localhost:9081/actuator/health/readiness || exit 1
```

It lives in the Dockerfile rather than in `docker-compose.yml` so the image knows how to check itself — `docker run` on it alone reports health, with no orchestration file involved. Compose picks it up automatically.

`--start-period=60s` is the number that matters. Spring Boot takes twenty to thirty seconds to come up, and failures during the start period do not count toward `--retries`. Without it, a slow start would be mistaken for a failure.

This is why `docker compose ps` now shows `(healthy)` or `(unhealthy)` for all eleven containers instead of only PostgreSQL, and why this command became useful:

```bash
docker compose up -d --wait
```

`--wait` blocks until every container reports healthy and exits non-zero if any does not. It is how a CI pipeline verifies a stack actually came up rather than merely launched.

One caveat: `restart: unless-stopped` does **not** restart a container that turns unhealthy. Docker marks it and leaves it running. Acting on an unhealthy container is an orchestrator's job, and is one of the things Kubernetes does that Compose does not.

**To see it work**, stop the database and wait ninety seconds:

```bash
docker compose stop postgres
docker compose ps -a
```

The seven data services turn `unhealthy`. Eureka, the Gateway and reporting stay `healthy` — they have no database, so they are correctly unaffected. Start PostgreSQL again and all seven recover on their own within a minute, with no restarts.

### The `init-db.sql` File

This file sits in the project root and creates the seven databases:

```sql
CREATE DATABASE food_item_db;
CREATE DATABASE beneficiary_db;
...
```

Docker runs it automatically the very first time the PostgreSQL container starts with an empty data volume, because the compose file mounts it into `/docker-entrypoint-initdb.d/`.

**It does not run again** on later starts, because by then the volume already has data. If you change this file, you must delete the volume first:

```bash
docker compose down -v
docker compose up -d
```

The `-v` deletes the volume and everything in it.

### Viewing the Container's Databases in pgAdmin

Add a **new server** in pgAdmin:

| Field | Value |
|---|---|
| Host | `localhost` |
| Port | **5434** |
| Username | `postgres` |
| Password | the one from Step 1 |

Name it something like "Docker PG 18" so you do not confuse it with your own installation on 5432.

### Common Docker Problems

| Problem | Cause | Fix |
|---|---|---|
| `port is already allocated` | A service is running outside Docker on the same port | Stop it, then `docker compose up -d` again |
| `container foodlink-postgres is unhealthy` | PostgreSQL failed to start | `docker compose logs postgres` — the reason is in the first few lines |
| `in 18+, these Docker images are configured to store database data in...` | The volume is mounted at `/var/lib/postgresql/data`, which is the PostgreSQL 15–17 path | Mount it at `/var/lib/postgresql` instead, then `docker compose down -v` and start again |
| `password authentication failed` | The password in `docker-compose.yml` does not match `application.properties` | Make them the same, then `docker compose down -v` and start again |
| A service is missing from Eureka | Its Spring context failed to start, so it never registered | `docker compose logs <service>` — the real error sits just above `APPLICATION FAILED TO START` |
| Code changes have no effect | The container is still running the old image | `docker compose up -d --build <service>` |
| `repo.maven.apache.org:443 failed to respond` during build | Maven Central dropped the connection mid-download | Run the build again. Docker keeps the layers that already succeeded |
| Databases are empty after editing `init-db.sql` | That script only runs on a brand-new volume | `docker compose down -v`, then `docker compose up -d` |
| A container shows `(unhealthy)` | Its readiness probe is failing | `docker exec <container> curl -s http://localhost:<management-port>/actuator/health` names the failing component |
| A service is `(healthy)` but its database is down | The readiness group is missing `db` | Add `management.endpoint.health.group.readiness.include=readinessState,db`, then rebuild that image |
| A build fails on one random service with Maven resolution errors | Ten parallel builds writing one shared Maven cache | Use `sharing=locked` on the cache mount, or build one service at a time |
| `/actuator/health/readiness` returns only `{"status":"UP"}` | Health groups have their own `show-details`, which defaults to `never` | Expected. Use `/actuator/health` to see the components |
| `Schema validation: missing table [x]` | Flyway did not run, so there is nothing for Hibernate to validate | Check the logs for a Flyway banner. No banner at all means the auto-configuration module is missing — use `spring-boot-starter-flyway`, not `flyway-core` |
| Flyway prints nothing at all, no error | On Spring Boot 4, `flyway-core` alone does not wire Flyway into Spring | Replace it with `org.springframework.boot:spring-boot-starter-flyway` |
| `Validate failed: Migration checksum mismatch` | An already-applied migration file was edited | Revert the edit and put the change in a new `V2__` file. Migrations are append-only |
| `Unsupported Database: PostgreSQL` | Flyway 10+ keeps each engine in its own module | Add `org.flywaydb:flyway-database-postgresql` |
| Containers marked unhealthy on a slow machine | Eleven JVMs starting at once; context init alone can take 48s | Raise `--start-period` in the Dockerfile. It only delays declaring failure, never success |
| Swagger UI loads but a service's document fails to fetch | The browser is being asked for a cross-origin request | Make sure the document is fetched through the Gateway (`/docs/<service>/v3/api-docs`), not from the service's own port |
| A service is missing from the Swagger UI dropdown | Its `/docs/...` route or its `springdoc.swagger-ui.urls[N]` entry is absent, or two routes share an index | `Select-String -Path api-gateway/src/main/resources/application.properties -Pattern "routes\[\d+\]\.id"` and check for duplicate indices |
| springdoc added but no `/swagger-ui.html` | On Spring Boot 4 the 2.x springdoc line does not apply | Use springdoc **3.2.0** or later |

---

## 8. How to Run Without Docker

This is the original way: PostgreSQL installed on your machine, and the ten services started one by one from your IDE.

It is more work than Section 7, but it is still worth knowing. Running a service from the IDE gives you breakpoints, hot reload, and instant restarts — all of which are slower or harder inside a container. Most developers use Docker to run the services they are *not* working on, and the IDE for the one they are.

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

The first time each service starts, **Flyway** creates its tables by running `src/main/resources/db/migration/V1__initial_schema.sql`. Hibernate creates nothing — it is set to `validate` and only checks that the entity classes match what Flyway built.

Watch for these lines in the startup log:

```
FlywayExecutor : Database: jdbc:postgresql://localhost:5432/food_item_db
DbMigrate      : Migrating schema "public" to version "1 - initial schema"
DbMigrate      : Successfully applied 1 migration to schema "public", now at version v1
```

Check in pgAdmin under each service's own database → Schemas → public → Tables. Alongside your tables you will find `flyway_schema_history`, which is how Flyway remembers what it has already run.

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
| `Failed to bind properties under 'eureka.instance.prefer-ip-address' to boolean` | A stray character in `application.properties`, such as `true~` | Remove it. The whole Spring context fails on one bad property, so the service never registers |

---

## 9. API Reference

### The Live Version

The table below is written by hand and can drift. The generated documentation cannot:

**http://localhost:8080/swagger-ui.html**

One page, with a dropdown listing all eight APIs. For each endpoint it shows the request and response shapes, which fields are required, the allowed enum values, and the numeric ranges — all read from the controllers, the DTO records and the Bean Validation annotations at startup. Add a field to an entity and it appears there on the next restart.

There is a **Try it out** button on every endpoint: fill in the form, press Execute, and the real request goes through the Gateway. No Postman needed for a quick check.

Each service also serves its own:

```
http://localhost:8081/swagger-ui.html     one service's page
http://localhost:8081/v3/api-docs         the raw OpenAPI JSON
```

The hand-written reference below remains because it is easier to read in a text file, and because it explains *why* endpoints exist rather than only what they accept.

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

## 10. Design Decisions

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

### Multi-Stage Docker Builds

**What was done:** Each Dockerfile has two stages. The first compiles the project with Maven. The second copies only the finished `.jar` into a clean image that holds just the Java runtime.

**Why:** A single-stage image would ship Maven, the full source code, and the downloaded dependency cache to every machine that runs it — several hundred megabytes of things that are useless at runtime, plus your source code handed to anyone who pulls the image.

The two-stage version keeps none of that. The seven data services come out at 185 MB each, the Gateway at 172 MB, and reporting at 157 MB.

That last number is worth noticing: `reporting-service` is the smallest because it has no database, so its `pom.xml` carries neither JPA nor the PostgreSQL driver. The image size reflects a real architectural fact.

### Running PostgreSQL in a Container

**What was done:** Docker Compose runs PostgreSQL itself, and `init-db.sql` creates all seven databases on first start.

**Why:** It makes the project genuinely portable. Someone can clone the repository and have the whole system running with one command, with nothing installed but Docker — no PostgreSQL to set up, no databases to create by hand, no password to configure in seven files.

**A detail that cost an hour:** PostgreSQL 18 changed where the official image stores its data. Versions 15 to 17 used `/var/lib/postgresql/data`, which is what almost every tutorial still shows. Version 18 writes into a version-named subdirectory — `/var/lib/postgresql/18/docker` — so that a later `pg_upgrade` to version 19 can sit beside it in the same volume. The volume must therefore be mounted one level higher, at `/var/lib/postgresql`. Mounting the old path makes the container start and then refuse to become healthy.

**Honest note:** In production the database would not be a container at all. It would be a managed service such as Amazon RDS or Google Cloud SQL, which handles backups, failover and upgrades. A containerised database is right for local development and for demos, not for real data.

### Container Addresses as Environment Variables, Not Edited Properties

**What was done:** `docker-compose.yml` passes `SPRING_DATASOURCE_URL` and `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE` as environment variables. The `application.properties` files were left untouched and still say `localhost`.

**Why:** The obvious approach — editing `localhost` to `postgres` in seven properties files — works in Docker and immediately breaks running anything from the IDE. You would then be editing the same seven files back and forth depending on how you wanted to run the project, and eventually committing the wrong version.

Spring Boot reads environment variables with a higher priority than properties files, and maps `SPRING_DATASOURCE_URL` to `spring.datasource.url` automatically. So the properties file holds the default that suits local development, and Docker overrides it at runtime. Both modes work from the same committed code, with nothing to remember.

This is the standard approach for containerised Spring applications, and it is the same mechanism you would later use to inject real secrets from a secrets manager instead of storing them in a file.

### Actuator on a Separate, Unpublished Port

**What was done:** Every service runs its Actuator endpoints on a second port — 9080 to 9088, and 9761 for Eureka — mirroring its application port. None of those ports appear in `docker-compose.yml`, so they exist only on the private Docker network.

**Why:** Health, diagnostics and metrics are for operators, not for API clients. Splitting them onto their own port means they can be firewalled separately and can never be reached from outside, and it also removes any chance of the Gateway accidentally routing `/actuator/**` through to a service.

You can verify the isolation. From inside the network it answers:

```bash
docker exec foodlink-food-item curl -s http://localhost:9081/actuator/health
```

From Windows it does not:

```bash
curl http://localhost:9081/actuator/health
# Failed to connect to localhost:9081 - Could not connect to server
```

### Exposing Only `health` and `info`

**What was done:**

```properties
management.endpoints.web.exposure.include=health,info
```

**Why:** Most guides show `include=*`. That is a serious hole. It serves `/actuator/env`, which prints every configuration property the application holds — **including `spring.datasource.password` in plain text**. It also serves `/actuator/heapdump`, which hands anyone a complete memory dump of the running process.

Two endpoints are exposed and the rest return 404. Even on an internal port, there is no reason to serve things nothing asks for.

`management.endpoint.health.show-details=always` is set, which would normally be too revealing. It is acceptable here only because the port is unpublished. If that port were ever exposed, this would have to become `when-authorized`.

### Liveness and Readiness as Separate Probes

**What was done:**

```properties
management.endpoint.health.probes.enabled=true
management.endpoint.health.group.readiness.include=readinessState,db
```

The second line is on the seven data services only.

**Why:** Spring Boot creates two health groups:

- `/actuator/health/liveness` — is this process broken beyond recovery? If it fails, restart the container.
- `/actuator/health/readiness` — can this service accept traffic right now? If it fails, stop routing to it, but do not restart it.

The distinction is the point. A service whose database is briefly unreachable is **not ready**, but restarting it will not help — it comes back and still finds no database. Treating the two as one is how a short outage becomes a crash loop.

**A detail that is easy to miss:** `probes.enabled=true` creates the groups, but by default `readiness` contains only `readinessState`, which is an application-lifecycle flag that knows nothing about the database. Without the second line, a service with a dead database still reports `readiness: UP`. The line adds `db`, so the probe opens a real connection.

Eureka is deliberately **not** in the readiness group. A service can still answer direct requests while the registry is down, and including it would mark all nine services unhealthy the moment Eureka restarted.

The liveness group is left at its default for the same reason stated above: liveness failing means "restart me", and a database outage is not something a restart fixes.

### Reporting Real Health to Eureka

**What was done:**

```properties
eureka.client.healthcheck.enabled=true
```

**Why:** By default a service tells Eureka it is `UP` as long as its heartbeat thread is running — even when its database is unreachable and every request it receives will fail. With this enabled, the registry reports the actual Actuator health status instead.

The Gateway then stops routing to a service that cannot serve, and `reporting-service`'s graceful degradation gets accurate information rather than optimistic information.

### Graceful Shutdown

**What was done:**

```properties
server.shutdown=graceful
spring.lifecycle.timeout-per-shutdown-phase=20s
```

**Why:** `docker compose stop` sends `SIGTERM`. Without this, Tomcat dies immediately and any request being processed is dropped — a half-written distribution record, a procurement order that never saved. With it, the server stops accepting new requests, finishes what is in flight, and then exits.

Two lines, and it is the difference between a demo and something that could hold real data.

### A Locked Maven Cache in the Build

**What was done:**

```dockerfile
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn clean package -DskipTests -B
```

**Why:** `docker compose build` builds all ten services in parallel by default. Cache mounts default to `sharing=shared`, which lets all ten Maven processes write to the same local repository simultaneously — and that reliably corrupts artifacts mid-download. The symptom is a build failing on one random service with resolution errors that make no sense.

`sharing=locked` makes the builds queue for the cache instead. It costs nothing in practice: the first build fills the cache and the nine after it read from it, which is faster overall than ten builds downloading everything at once and competing for the same disk.

This matters for anyone cloning the repository, since `docker compose up --build` is the documented way to start it.

### One Circuit Breaker Per Downstream Service

**What was done:** `reporting-service` keeps seven independent circuit breakers, each named after the service it guards — the same name the client's `getServiceName()` returns, and the same name Eureka uses.

**Why:** A single shared breaker would open on one service's failures and reject calls to all six healthy ones. The breakers are created on demand from `getServiceName()` in `BaseServiceClient`, so adding an eighth client would get its own breaker with no configuration at all.

**Measured effect**, with `inventory-service` stopped: the dashboard went from 9.83 s to 0.28 s once the breaker opened, with an identical response body. The slow version is what the code did before — waiting out a connect timeout, three times over because of retry, for a service it had already failed to reach seconds earlier.

### Retry Must Not Retry Into an Open Circuit

**What was done:**

```properties
resilience4j.retry.configs.default.ignore-exceptions=io.github.resilience4j.circuitbreaker.CallNotPermittedException
```

**Why:** Retry wraps the circuit breaker, not the other way round. That ordering is correct — a transient blip should be retried before it is counted as a failure. But it means that when the breaker is open, each request would burn three attempts, every one of them rejected instantly for the same reason.

`CallNotPermittedException` means the breaker has already made its decision. There is nothing to retry. One line of config removes two wasted attempts per request.

Retrying at all is only safe because every call this service makes is a `GET`. Nothing is written twice.

### 4xx Responses Do Not Count as Failures

**What was done:**

```properties
resilience4j.circuitbreaker.configs.default.ignore-exceptions=org.springframework.web.client.HttpClientErrorException
```

**Why:** `RestClient` throws on any non-2xx response, including 404 and 400. But a 404 means "that record does not exist" — a normal business answer from a perfectly healthy service. Left unconfigured, routine 4xx responses would accumulate toward the failure rate and eventually open a circuit on a service that was never broken.

5xx responses and connection errors still count, which is the distinction that matters: the service being wrong about one record is not the service being down.

### Slow Calls Count as Failures

**What was done:**

```properties
resilience4j.circuitbreaker.configs.default.slow-call-duration-threshold=3s
resilience4j.circuitbreaker.configs.default.slow-call-rate-threshold=50
```

**Why:** A service that answers in 4.9 seconds every single time never technically fails, so a failure-rate-only breaker would never trip — while the dashboard became unusable. Treating slow as failing catches a degraded service, not just a dead one.

The threshold was verified rather than guessed. On first use each breaker recorded exactly one slow call — cold start, first Eureka lookup, first TCP connection. Across the following requests `slowCalls` stayed at 1 while `bufferedCalls` climbed to 10 and then the slow call slid out of the window entirely. Normal calls are far below 3 seconds, so the threshold does not fire on healthy traffic.

### An Open Circuit Must Not Mark the Service Unhealthy

**What was done:**

```properties
resilience4j.circuitbreaker.configs.default.register-health-indicator=true
resilience4j.circuitbreaker.configs.default.allow-health-indicator-to-fail=false
```

**Why:** Registering the health indicator makes breaker state visible in `/actuator/health`, which is useful. But by default an open breaker reports `DOWN`, and that would be wrong here.

`reporting-service` with a dead downstream is **working exactly as designed**. Graceful degradation is the feature. Marking the container unhealthy would invert the meaning of the health check built earlier: it would report a problem in `reporting-service` when the problem is somewhere else entirely, and it would do so precisely when reporting is doing its job.

### Setter Injection in `BaseServiceClient`

**What was done:** the circuit breaker and retry registries reach `BaseServiceClient` through one `@Autowired` setter rather than through the constructor.

**Why:** Constructor injection is the right default, and it is used everywhere else in this project. But this base class has seven subclasses, and constructor injection would mean each of them declaring and forwarding two parameters it never touches — and all seven changing again the next time a resilience concern is added.

The registries are cross-cutting infrastructure, not domain collaborators. A base class with many subclasses is the recognised exception to the constructor rule.

**Honest cost:** the fields cannot be `final`, and a client built with `new` in a unit test would have null registries. That is a real trade-off, accepted deliberately rather than overlooked.

### Flyway Owns the Schema, Hibernate Only Validates

**What was done:** every data service has `src/main/resources/db/migration/V1__initial_schema.sql`, and `spring.jpa.hibernate.ddl-auto` changed from `update` to `validate`.

**Why `update` had to go.** Three reasons, and the first one already cost real time on this project:

1. **Hibernate only adds; it never removes.** When `benificiaries` was misspelled and corrected, Hibernate created the new column and left the old `benificiary_id NOT NULL` behind. Every insert then failed with a not-null violation, and the only fix was to drop the table. That worked because the data was disposable. On a real database it would not have been.

2. **No record of what changed, or when.** The schema lived only in the entity classes and whatever Hibernate had done to the database at some point in the past. Nobody could tell whether two environments matched.

3. **It mutates live data.** `update` lets Hibernate decide, at startup, how to alter tables holding real records. That is not something to run in production.

**What `validate` does instead:** Hibernate creates and alters nothing. At startup it compares the entity classes against the real tables and refuses to start if they disagree, naming the table and column. A mistyped field now fails in two seconds with a clear message, rather than silently at the first failed insert.

This was not theoretical. The first run after the switch failed with `Schema validation: missing table [food_items]` — Flyway had not run, and `validate` said so immediately. Under `update` the table would simply have been created and the real problem hidden.

### V1 Was Captured From the Database, Not Written From Memory

**What was done:** `pg_dump --schema-only` on each of the seven databases, then rewritten as readable DDL and checked against the original.

**Why:** Only the database knows exactly what Hibernate produced — every column type, every nullability, the CHECK constraints the enums generated, the identity sequences. Writing `V1` from the entity classes would have looked right and drifted in small ways, and `validate` would then refuse to start.

The result was verified before being committed: all seven migrations were run on a real PostgreSQL server and the outcome compared against the dump. **101 columns matched on name, type, length and nullability; 16 CHECK constraints, 3 UNIQUE and 9 primary keys all matched.**

The one deliberate difference is naming. Hibernate called a unique constraint `ukp3n4q9vicw6fmy9h0cnkj67cb`; the migration calls it `uk_food_items_name`. Constraint names do not affect `validate`, which checks only tables, columns and types — so the rename is free, and the next person to read a constraint-violation error gets a message that means something.

### A Clean Start Instead of `baseline-on-migrate`

**What was done:** the volume was deleted and Flyway built all seven schemas from nothing.

**Why:** Flyway offers `spring.flyway.baseline-on-migrate=true`, which records an existing schema as "version 1 already applied" and never runs `V1`. That is the correct option when adopting Flyway on a production database you cannot wipe.

It is the wrong option here. With `baseline-on-migrate`, `V1` would sit in the repository having never run, and the first person to clone the project would discover it was broken. The data was disposable, so the migration was tested the only way that proves anything: on an empty database.

### Migrations Are Append-Only

**What was done:** nothing yet, but it is the rule this setup establishes.

Flyway stores a checksum of every migration it applies. Editing `V1__initial_schema.sql` after it has run makes Flyway refuse to start, reporting a checksum mismatch. That is the feature, not an obstacle: it guarantees the file in the repository is the file that ran.

Schema changes therefore go in `V2__`, `V3__` and so on. To add an index, write `V2__add_lookup_indexes.sql`; to add a foreign key between `programme_enrollments` and `nutrition_programmes`, write `V3__add_enrollment_fk.sql`. The migration folder becomes a history of the schema, in order, in git.

### On Spring Boot 4, Add the Technology Starter — Not the Raw Library

**What happened:** `flyway-core` and `flyway-database-postgresql` were added, the migrations were in the jar, the configuration was correct — and Flyway never ran. **No error, no banner, no log line at all.** The only symptom was Hibernate reporting a missing table.

**Why:** Spring Boot 4 split auto-configuration out of `spring-boot-autoconfigure` into per-technology modules. `flyway-core` puts the library on the classpath, but nothing wires it into Spring, so Flyway is simply never invoked. The fix is `org.springframework.boot:spring-boot-starter-flyway`, which brings the auto-configuration module with it.

This is the third time the same restructuring bit this project:

| Spring Boot 3 | Spring Boot 4 |
|---|---|
| `spring-boot-starter-web` | `spring-boot-starter-webmvc` |
| `spring-boot-starter-aop` | `spring-boot-starter-aspectj` |
| `flyway-core` alone was enough | `spring-boot-starter-flyway` required |

The first two fail loudly at build time. The third fails **silently at runtime**, which is far worse. The rule worth remembering: on Spring Boot 4, depend on the Spring Boot starter for a technology, not on the technology's own jar.

Note also that since Flyway 10 each database engine lives in its own module, so `flyway-database-postgresql` is needed alongside the starter.

### Documentation Generated From Code, Not Written Beside It

**What was done:** every service carries `springdoc-openapi-starter-webmvc-ui` (the Gateway carries the WebFlux build) and an `OpenApiConfig` class giving the API a title, description and version.

**Why:** the API Reference in this file is written by hand, and a hand-written API document is a second source of truth that slowly becomes a lie. springdoc reads the controllers, the DTO records and the Bean Validation annotations at startup, so the generated document cannot drift from the code.

The validation work pays off twice here. `@Min(0) @Max(120)` on `age` appears in the schema as `minimum: 0, maximum: 120`. `@Enumerated(EnumType.STRING)` turns into a list of allowed values. `@NotNull` marks a field required. None of that was written for the documentation; it was already there to enforce the rules.

**Version note:** springdoc **3.2.0** is the line that supports Spring Boot 4 — the 2.x line stops at Boot 3.5. The version is pinned explicitly because Spring Boot's parent manages Spring's own libraries, not third-party ones.

### The Docs Are Routed Through the Gateway

**What was done:** eight routes expose each service's `/v3/api-docs` under `/docs/<service>/`, and the Gateway's Swagger UI lists those paths.

**Why:** the obvious approach is to point Swagger UI straight at `http://localhost:8081/v3/api-docs`. That fails. A page served from port 8080 fetching JSON from port 8081 is a cross-origin request, and springdoc sends no CORS headers for it. Routing through the Gateway keeps everything on one origin — and keeps working when the individual service ports are eventually closed to the host.

Each document also declares the Gateway as its server, so **Try it out** sends requests to `localhost:8080` rather than to a service directly.

**Where the docs live:** on each service's main port, not the management port. Health and metrics are for operators and stay internal; API documentation is part of the API surface and belongs with it. In production this would be disabled with `springdoc.swagger-ui.enabled=false` or placed behind authentication.

### Name an Aggregate After What It Counts

**What was done:** the dashboard's `procurements.totalCost` became two fields — `deliveredCost` and `committedCost`.

**Why:** the original field summed only procurements with status `DELIVERED`. That is a reasonable rule — money spent, not money committed — but the name did not say so. A system holding two live orders worth 42,500 reported `total: 2, totalCost: 0`, which is accurate and reads exactly like a bug.

This was found by testing, not by reading the code: the number looked wrong, and the only way to tell a correct surprising number from an incorrect one was to change a procurement to `DELIVERED` and watch the figure move.

The lesson generalises. An aggregate that silently filters needs a name that admits it, or a reader will either file a false bug or, worse, trust the wrong number.

### Degradation Has to Be Everywhere, Not Almost Everywhere

**What was done:** `/api/reports/stock-alerts` now returns a `StockAlertReportDTO` with `ReportMetadata`, and catches `ServiceUnavailableException` around both of its client calls.

**Why:** it was the one report that did neither. It returned a bare `List<StockAlertDTO>` and called `inventoryClient.getAllInventory()` with no try/catch — so with inventory-service down it threw, and the endpoint returned **500** while every other report returned 200 with the gap named.

A bare `[]` was also ambiguous in a way this project is careful to avoid elsewhere: it could mean "no alerts" or "we never managed to look". `alerts` is now `null` when the data could not be fetched and `[]` when there genuinely are none, matching the null convention used throughout the reporting service.

Worth noting how it was found. Every endpoint returned 200 in the happy path, including this one. The gap only appeared when a service was deliberately stopped — which is the argument for testing failure states rather than only success.

---

## 11. Project Structure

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
├── reporting-service/          (8088)
├── docker-compose.yml          Runs all eleven containers together
├── init-db.sql                 Creates the seven databases on first start
└── README.md
```

Every service folder also contains a `Dockerfile` next to its `pom.xml`, which describes how to build that service into an image.

### Inside a Domain Service

Every domain service follows the same layout:

```
service-name/
├── src/main/java/com/foodlink/service_name/
│   ├── ServiceNameApplication.java   Starts the application
│   ├── entity/                       Database tables as Java classes
│   ├── repository/                   Database access (interfaces)
│   ├── service/                      Business rules
│   ├── controller/                   HTTP endpoints
│   └── exception/                    Error handling
└── src/main/resources/
    ├── application.properties
    └── db/migration/
        └── V1__initial_schema.sql    The schema, as versioned SQL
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
- A Dockerfile for every service, building images of 157–185 MB
- Docker Compose running the whole system — eleven containers, one command
- Spring Boot Actuator on an unpublished management port, with liveness and readiness probes, so every container reports whether it can actually serve requests
- Graceful shutdown on SIGTERM
- Resilience4j circuit breakers and retries on all seven cross-service calls, cutting the dashboard from 9.83 s to 0.28 s when a service is down
- Flyway migrations owning every schema, with Hibernate set to `validate` so it creates nothing and refuses to start on a mismatch
- OpenAPI documentation generated from the code, aggregated into one Swagger UI at the Gateway covering all eight APIs

**Not yet built:**
- Authentication and authorisation (the API is currently open)
- A web frontend
- Automated tests
