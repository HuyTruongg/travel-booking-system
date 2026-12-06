# Travel Booking System

CS 157A Term Project: a three-tier web application for searching flights and hotel rooms, making bookings, and processing payments, backed by a MySQL database.

## Project Overview

Customers can search for flights and hotel rooms, create bookings, pay for them, and modify or cancel them. Administrators can manage airlines, flights, hotels, and rooms, and delete customers or bookings.

The application follows a **three-tier architecture**:

| Tier                  | Technology                                | Where in the code |
| ---                   | ---                                       | --- |
| Presentation          | Thymeleaf HTML pages and CSS              | `src/main/resources/templates/`, `src/main/resources/static/` |
| Application (logic)   | Java Spring Boot controllers and services | `controller/`, `service/` packages |
| Data access           | JDBC data access objects (DAOs)           | `dao/` package |
| Database              | MySQL 8                                   | `database/` SQL scripts |

All database access uses **JDBC** through the MySQL Connector/J driver. Every query is written as SQL by hand and run with parameterized statements. **No ORM** (no Hibernate or JPA) is used.

### Features

| Feature | URL | SQL operations |
| --- | --- | --- |
| Flight search: by route, date, and passengers; sort by price or departure time | `/flights/search` | SELECT |
| Hotel search: by city, dates, guests, and minimum star rating; only rooms free for the whole stay | `/hotels/search` | SELECT |
| Create, view, modify, and cancel bookings | `/bookings`, `/bookings/new` | SELECT, INSERT, UPDATE |
| Pay for a booking | `/bookings/{id}` | INSERT, UPDATE |
| Customer account: register, sign in by email, edit profile | `/customer` | SELECT, INSERT, UPDATE |
| Admin: add, edit, and delete airlines, flights, hotels, and rooms; delete customers and bookings | `/admin` | INSERT, UPDATE, DELETE |
| List airlines | `/airlines` | SELECT |

## Required Software

| Software | Version | Notes |
| --- | --- | --- |
| Java JDK | 21 | e.g. Eclipse Temurin 21. Check with `java -version`. |
| MySQL Server | 8.0.16 or newer | Needed to enforce the schema's `CHECK` constraints. |
| MySQL Workbench | 8.x | Optional; used to run the SQL scripts. The `mysql` command line works too. |
| Git | any recent | To clone the repository. |
| Maven | not needed | The project includes the Maven wrapper (`mvnw` / `mvnw.cmd`), which downloads Maven automatically. |

An IDE is optional. The team used VS Code with the **Extension Pack for Java** and **Spring Boot Extension Pack**.

### Dependencies

Maven downloads these from `pom.xml` the first time you build:

- Spring Boot 4.1.2: Web MVC, Thymeleaf, JDBC, DevTools, Actuator
- MySQL Connector/J: the JDBC driver
- Spring Boot test starters: for the JUnit tests in `src/test/`

## Directory Structure

```
travel-booking-system/
├── README.md
└── travel-booking/                      <- the Spring Boot project (open this folder in your IDE)
    ├── pom.xml                          Maven build file and dependencies
    ├── mvnw, mvnw.cmd                   Maven wrapper (macOS/Linux, Windows)
    ├── local.properties                 your database login (you create this; not in Git)
    ├── database/
    │   ├── create_schema.sql            creates the database, all 9 tables, keys, and constraints
    │   └── initialize_data.sql          inserts at least 15 rows into every table (no NULLs)
    └── src/
        ├── main/java/com/travelbooking/
        │   ├── TravelBookingApplication.java    main class: starts the app
        │   ├── controller/              presentation tier: URLs and pages
        │   ├── service/                 logic tier: validation and business rules
        │   ├── dao/                     data access: all SQL and JDBC code
        │   └── model/                   plain Java classes that hold data
        ├── main/resources/
        │   ├── application.properties   database URL and settings
        │   ├── templates/               HTML pages (Thymeleaf)
        │   └── static/style.css         shared styling
        └── test/java/com/travelbooking/ JUnit tests
```

**Naming conventions:** each feature uses one class per tier, named after the feature: `FlightDao` → `SearchService` → `SearchController` → `flight-search.html`. Database tables use singular names in PascalCase (`Flight`, `Hotel_Booking`), and columns use snake_case (`departure_time`).

## Setup

All paths below are relative to the repository folder, so the project can be cloned anywhere. No absolute paths need to be configured.

### 1. Clone the repository

```bash
git clone https://github.com/HuyTruongg/travel-booking-system.git
cd travel-booking-system/travel-booking
```

### 2. Create the database

Make sure the MySQL server is running, then run the two scripts **in this order**.

**With MySQL Workbench:** connect to your local instance, then use **File → Open SQL Script…** to open `database/create_schema.sql`. Click the ⚡ button to run it. Repeat for `database/initialize_data.sql`.

**With the command line:**

```bash
mysql -u root -p < database/create_schema.sql
mysql -u root -p < database/initialize_data.sql
```

To check that it worked, run `SELECT COUNT(*) FROM travel_booking.Airline;`. It should return **15**.

> **Warning:** `create_schema.sql` starts with `DROP DATABASE IF EXISTS travel_booking`. Running it again deletes all data, so always run `initialize_data.sql` again afterward.

### 3. Configure the database connection

The connection URL is in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/travel_booking
spring.config.import=optional:file:./local.properties
```

Your MySQL username and password go in a file named **`local.properties`**. Create it in the `travel-booking/` folder, next to `pom.xml`:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

`local.properties` is listed in `.gitignore`, so passwords are never committed. Each team member keeps their own copy.

If MySQL runs on a different port or host, override the URL in `local.properties` too, e.g. `spring.datasource.url=jdbc:mysql://localhost:3307/travel_booking`.

**How the connection works:** Spring Boot reads these settings and creates a pooled JDBC `DataSource` (HikariCP). Each DAO receives the `DataSource` and calls `getConnection()`, then runs SQL with `PreparedStatement` and reads results from a `ResultSet`. Connections go back to the pool when each `try`-with-resources block ends.

## Running the Application

Run all commands from the **`travel-booking/`** folder. `local.properties` is found relative to the folder the app runs from. Running from the parent folder causes `Access denied for user ... (using password: NO)`.

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
chmod +x mvnw          # only needed once, if you get "permission denied"
./mvnw spring-boot:run
```

**From VS Code:** open the `travel-booking` folder (**File → Open Folder**), open `TravelBookingApplication.java`, and click **Run** above `main`.

Wait for `Started TravelBookingApplication` in the terminal, then open **http://localhost:8080**. To stop the app, press **Ctrl+C** in the terminal, or click ■ in VS Code.

## Running the Tests

```bash
mvnw.cmd test        # Windows
./mvnw test          # macOS / Linux
```

The tests in `BookingFlowTests` run against your local `travel_booking` database and roll back their changes. They need MySQL running and a flight in the future with at least 3 free seats. The sample flights are dated December 2026 to January 2027.

## Troubleshooting

| Error | Cause and fix |
| --- | --- |
| `Access denied for user '...' (using password: NO)` | `local.properties` was not found. Check that it is next to `pom.xml` and that you run the app from the `travel-booking/` folder. |
| `Access denied for user 'root'@'localhost' (using password: YES)` | Wrong password in `local.properties`. |
| `Unknown database 'travel_booking'` | Run `create_schema.sql` and `initialize_data.sql` (Setup step 2). |
| `Communications link failure` | The MySQL server is not running. Start it (Windows: Services → MySQL80). |
| `Port 8080 was already in use` | Another copy of the app is still running. Stop it first. |
| `Table '...' doesn't exist` on macOS/Linux | Table names are case-sensitive there. Use the exact names from `create_schema.sql` (`Flight`, not `flight`). |

## Team

| Member    | Responsibilities |
| Gia       | Database schema and sample data, project setup, flight search, hotel search |
| Aneesh     Bookings (create, view, modify, cancel) and payments |
| Krishna   | Customer accounts, admin management of airlines, flights, hotels, and rooms, deleting customers and bookings |
