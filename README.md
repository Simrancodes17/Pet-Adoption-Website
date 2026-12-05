# PawHaven — Online Pet Adoption Platform

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Tomcat 10.1](https://img.shields.io/badge/Tomcat-10.1-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black)](https://tomcat.apache.org/)
[![Jakarta EE 10](https://img.shields.io/badge/Jakarta%20EE-10-F05032?style=for-the-badge&logo=jakarta&logoColor=white)](https://jakarta.ee/)
[![Maven 3.9](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![JDBC](https://img.shields.io/badge/JDBC-HikariCP-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://github.com/brettwooldridge/HikariCP)

A full-stack Java web application designed to connect animal shelters with prospective pet adopters. Built with **Java 17**, **Jakarta Servlets**, **JSP/JSTL**, and **pure JDBC** on **Apache Tomcat 10.1**, PawHaven provides a role-based adoption workflow, visual social discovery feed, dynamic multi-species search, and concurrency-safe adoption processing with atomic transactions.

---

## 📑 Table of Contents

- [Project Overview](#-project-overview)
- [Visual Showcase & Screenshots](#-visual-showcase--screenshots)
- [System Architecture](#-system-architecture)
- [Key Features](#-key-features)
- [User Roles & Permissions](#-user-roles--permissions)
- [Technology Stack](#-technology-stack)
- [Project Directory Structure](#-project-directory-structure)
- [Database Architecture & Portability](#-database-architecture--portability)
- [Demo Credentials](#-demo-credentials)
- [Installation & Deployment Guide](#-installation--deployment-guide)
- [Testing & Verification](#-testing--verification)
- [Security Considerations](#-security-considerations)
- [Academic Rubric Alignment](#-academic-rubric-alignment)
- [Future Enhancements](#-future-enhancements)

---

## 🐾 Project Overview

### Problem Statement
Animal welfare organizations and rescue shelters often struggle with fragmented processes:
1. **Dispersed Listings:** Prospective adopters find it difficult to search adoptable animals across multiple shelters in a unified interface.
2. **Double-Approval Risks:** Simultaneous applications for the same animal can cause race conditions or uncoordinated approvals without transaction locking.
3. **Application Opacity:** Adopters lack real-time visibility into the review status of their adoption questionnaires.
4. **Administrative Overhead:** Unmoderated listings can reduce platform trust without proper verification pipelines.

### Objectives
PawHaven addresses these challenges through:
- **Centralized Pet Catalog:** Supporting 6 distinct animal species (Dogs, Cats, Rabbits, Birds, Hamsters, Turtles) with dynamic breed filtering.
- **Social Discovery Feed:** An engaging visual feed inspired by social platforms to showcase pets awaiting homes.
- **Concurrency-Safe Approvals:** Per-pet explicit locking (`ReentrantLock`) paired with multi-table JDBC ACID transactions to ensure only one applicant is approved per pet.
- **Role-Based Access Control (RBAC):** Distinct dashboards and capabilities for Adopters, Shelters, and Administrators.
- **Pure Java Web Architecture:** Strict MVC separation using Jakarta Servlets, JSP/JSTL, and raw JDBC without heavyweight frameworks like Spring Boot or Hibernate.

---

## 📸 Visual Showcase & Screenshots

All screenshots below represent the live, running web application deployed on Apache Tomcat 10.1:

### 1. Home Page & Discovery Feed
| Home Page & Interactive Hero | Instagram-Style Pet Discovery Feed |
|:---:|:---:|
| ![Home Page](docs/screenshots/homepage.png) | ![Pet Discovery Feed](docs/screenshots/feed.png) |
| *Homepage featuring 3D perspective hero cards and species counters* | *Social-style vertical discovery feed with story categories* |

### 2. Search & Pet Details
| Multi-Animal & Breed Search | Pet Details & Shelter Contact |
|:---:|:---:|
| ![Pet Search](docs/screenshots/search.png) | ![Pet Details](docs/screenshots/pet-details.png) |
| *Dynamic breed filtering for Dogs, Cats, Rabbits, Birds, Hamsters, Turtles* | *Full pet profile with vaccination status and direct adoption action* |

### 3. Adoption Workflow & Breed Directory
| Adoption Questionnaire Form | Educational Breed Directory |
|:---:|:---:|
| ![Adoption Application](docs/screenshots/adoption-application.png) | ![Breed Profiles](docs/screenshots/breeds.png) |
| *Structured adoption application questionnaire for applicants* | *Species and breed profiles with traits and care characteristics* |

### 4. Role-Specific Dashboards
| Shelter Management Dashboard | Platform Administrator Dashboard |
|:---:|:---:|
| ![Shelter Dashboard](docs/screenshots/shelter-dashboard.png) | ![Admin Dashboard](docs/screenshots/admin-dashboard.png) |
| *Shelter operations: pet listings, pending applications, review actions* | *System administration: user moderation, listing approvals, telemetry* |

| Adopter Dashboard & Application Tracker | Authentication & Quick Demo Login |
|:---:|:---:|
| ![Adopter Dashboard](docs/screenshots/adopter-dashboard.png) | ![Login Screen](docs/screenshots/login.png) |
| *Adopter dashboard tracking submitted applications and decisions* | *Login interface with one-click demo role population* |

---

## 🏛️ System Architecture

PawHaven follows a strict **Model-View-Controller (MVC)** layered architecture:

```mermaid
flowchart TD
    Client["Client Browser (HTTP / HTTPS)"]

    subgraph PresentationLayer ["1. Presentation Layer (View)"]
        JSP["JSP Templates + JSTL Tags\n(WEB-INF/jsp/*)"]
        StaticAssets["CSS, Vanilla JS & 3D Transforms\n(webapp/css, webapp/js, assets)"]
    end

    subgraph ControllerLayer ["2. Web & Controller Layer"]
        SecurityFilters["Security Filters\n(AuthenticationFilter, RoleAuthorizationFilter)"]
        Servlets["Jakarta Servlets\n(LoginServlet, FeedServlet, PetServlet,\nApplicationServlet, SearchServlet, AdminDashboardServlet, etc.)"]
        Lifecycle["AppLifecycleListener\n(ServletContextListener)"]
    end

    subgraph ServiceLayer ["3. Business Service Layer"]
        Services["Domain Services\n(PetService, ApplicationService, UserService, MessageService)"]
        Interfaces["Service Interfaces\n(PetServiceInterface, AdoptionServiceInterface)"]
        Notifications["Notification Polymorphism\n(EmailNotificationService, InAppNotificationService,\nConsoleNotificationService, CompositeNotificationService)"]
        Concurrency["Concurrency & Background Processing\n- AdoptionApprovalLockManager (ReentrantLock)\n- AdoptionMetricsTracker (synchronized methods)\n- NotificationThreadPool (ExecutorService)\n- SettingsCache (ConcurrentHashMap)"]
    end

    subgraph DAOLayer ["4. Data Access Layer (JDBC)"]
        DAOs["DAO Layer (Generic DAO<T>)\n(UserDAO, PetDAO, ApplicationDAO, AdoptionDAO, MessageDAO, SettingsDAO)"]
        ConnManagement["Connection Pool\nDBConnection / DBConnectionUtil (HikariCP)\nDual Mode: MySQL 8.0+ / Embedded H2 Fallback"]
    end

    subgraph PersistenceLayer ["5. Persistence Layer"]
        Database[("Relational Database\nMySQL 8.0+ (Primary) / H2 File DB (Fallback)")]
    end

    Client --> SecurityFilters
    SecurityFilters --> Servlets
    Servlets --> JSP
    Servlets --> Services
    Services --> Interfaces
    Services --> Notifications
    Services --> Concurrency
    Services --> DAOs
    DAOs --> ConnManagement
    ConnManagement --> Database
    JSP --> StaticAssets
    StaticAssets --> Client
    Lifecycle -.-> Concurrency
    Lifecycle -.-> ConnManagement
```

### End-to-End Adoption Lifecycle Flow

```mermaid
sequenceDiagram
    autonumber
    actor Adopter as Adopter
    actor Shelter as Shelter Staff
    participant AppServlet as ApplicationServlet
    participant AppService as ApplicationService
    participant LockMgr as AdoptionApprovalLockManager (ReentrantLock)
    participant DB as Relational Database (JDBC)
    participant Tracker as AdoptionMetricsTracker (synchronized)
    participant NotifPool as NotificationThreadPool (ExecutorService)

    Adopter->>AppServlet: POST /applications/apply (petId=1, details="...")
    AppServlet->>AppService: submitApplication(...)
    AppService->>DB: INSERT INTO applications (status='PENDING')
    AppService->>Tracker: recordSubmission() [synchronized]
    AppService-->>Adopter: Flash success ("Application submitted")

    Shelter->>AppServlet: POST /shelter/applications/review (action=approve, appId=10)
    AppServlet->>AppService: approveApplication(appId=10, shelterId=2)
    AppService->>LockMgr: executeWithLock(petId=1, task)
    Note over LockMgr: Acquires per-pet ReentrantLock<br/>Serializes concurrent approvals
    LockMgr->>DB: conn.setAutoCommit(false) [BEGIN TRANSACTION]
    LockMgr->>DB: UPDATE applications SET status='APPROVED' WHERE id=10
    LockMgr->>DB: UPDATE pets SET adoption_status='ADOPTED' WHERE id=1
    LockMgr->>DB: UPDATE applications SET status='REJECTED' WHERE pet_id=1 AND id!=10
    LockMgr->>DB: conn.commit() [COMMIT TRANSACTION]
    Note over LockMgr: Releases ReentrantLock
    AppService->>Tracker: recordApproval() [synchronized]
    AppService->>NotifPool: sendAdoptionStatusNotification(...)
    Note over NotifPool: Daemon worker thread<br/>processes notification asynchronously
    NotifPool-->>Adopter: Email / In-App Notification
    AppService-->>Shelter: Result.success ("Adoption finalized")
```

---

## ✨ Key Features

1. **Multi-Animal & Multi-Breed Support:**
   - Pre-configured support for **6 species**: Dogs, Cats, Rabbits, Birds, Hamsters, and Turtles.
   - Dynamic breed catalog synchronized via client-side AJAX requests without full page reloads.
   - Species-specific curated fallback graphics for non-dog animals.

2. **Instagram-Style Pet Discovery Feed:**
   - Clean vertical scrolling feed where each card presents a pet profile.
   - Horizontal discovery story categories (*New Pets*, *Urgent Adoption*, *Senior Pets*, *Puppies*, *Kittens*, *Recently Adopted*).
   - Instant "Adopt [Pet Name]" call-to-action button linking directly to the application form.

3. **Concurrency-Safe Adoption Processing:**
   - Fine-grained per-pet `ReentrantLock` managed by [`AdoptionApprovalLockManager`](src/main/java/com/petadoption/thread/AdoptionApprovalLockManager.java) prevents simultaneous approvals for the same pet.
   - Atomic multi-table updates (`applications` + `pets`) ensure database consistency.
   - Method-level synchronization in [`AdoptionMetricsTracker`](src/main/java/com/petadoption/thread/AdoptionMetricsTracker.java) keeps live adoption counters accurate under concurrent load.

4. **Asynchronous Notification Thread Pool:**
   - [`NotificationThreadPool`](src/main/java/com/petadoption/thread/NotificationThreadPool.java) offloads email and alert delivery onto background daemon threads (`ExecutorService`).
   - Prevents web request latency from slowing down user interactions.

5. **Role-Based Access Control & Persistent Sessions:**
   - Role-guarded routes enforced via [`AuthenticationFilter`](src/main/java/com/petadoption/filter/AuthenticationFilter.java) and [`RoleAuthorizationFilter`](src/main/java/com/petadoption/filter/RoleAuthorizationFilter.java).
   - HMAC-SHA256 signed remember-me cookie tokens ([`AuthTokenUtil`](src/main/java/com/petadoption/util/AuthTokenUtil.java)) restore authenticated sessions across browser restarts.

---

## 👥 User Roles & Permissions

| Role | Default Dashboard | Key Permissions | Target Use Cases |
|---|---|---|---|
| **Platform Administrator** | `/admin/dashboard` | `MANAGE_USERS`, `APPROVE_LISTINGS`, `VIEW_ANALYTICS`, `SYSTEM_SETTINGS` | Platform moderation, vetting shelter registrations, toggling user roles, monitoring system telemetry. |
| **Shelter Staff** | `/shelter/dashboard` | `CREATE_PET`, `EDIT_PET`, `REVIEW_APPLICATIONS`, `MESSAGE_ADOPTERS` | Creating and managing pet listings, reviewing questionnaires, approving/rejecting adoptions, messaging adopters. |
| **Adopter** | `/adopter/dashboard` | `BROWSE_PETS`, `SUBMIT_APPLICATION`, `TRACK_APPLICATION`, `MESSAGE_SHELTER` | Discovering animals, submitting adoption requests, tracking application status in real-time, communicating with shelters. |
| **Guest / Public** | `/home` | `VIEW_PUBLIC_LISTINGS`, `REGISTER`, `LOGIN` | Browsing listings, filtering by breed/species, viewing educational profiles, account registration. |

---

## 🛠️ Technology Stack

| Layer | Component | Version | Notes / Architectural Purpose |
|---|---|---|---|
| **Language** | Java (OpenJDK / Oracle JDK) | **17 (LTS)** | Modern Java features (records, text blocks, enhanced switches, streams). |
| **Web Container** | Apache Tomcat | **10.1.x** | Jakarta EE 10 servlet container running on port 8080. |
| **Web API** | Jakarta Servlet API | **6.0.0** | Controllers handling HTTP requests (`@WebServlet`). |
| **View Engine** | Jakarta JSP & GlassFish JSTL | **3.1.1 / 3.0.1** | Reusable templates (`<c:forEach>`, `<c:if>`, `<c:choose>`), zero scriptlets. |
| **Database Pool** | HikariCP | **5.1.0** | High-performance JDBC connection pooling (`DBConnectionUtil`). |
| **Primary DB** | MySQL Connector/J | **8.3.0** | Relational storage for production deployment. |
| **Fallback DB** | H2 Database Engine | **2.2.224** | Embedded file database for zero-configuration local evaluation. |
| **Logging** | SLF4J + SimpleLogger | **2.0.12** | Structured application event logging. |
| **Testing** | JUnit Jupiter (JUnit 5) | **5.10.2** | Automated unit and integration test suite. |
| **Build Tool** | Apache Maven | **3.9.x** | Dependency management and WAR packaging. |
| **Frontend** | HTML5, CSS3, Vanilla JS | Modern | Custom 3D CSS perspective cards, Bootstrap 5.3, Bootstrap Icons. |

---

## 📁 Project Directory Structure

```
pet-adoption-platform/
├── pom.xml                               # Maven project descriptor & build configuration
├── schema.sql                            # Relational schema (tables, foreign keys, indexes)
├── data.sql                              # Seed data (demo users, sample pets, applications)
├── db.properties.example                 # Template for custom database settings
├── README.md                             # Comprehensive project documentation
├── RUBRIC_MAPPING.md                     # Academic marking rubric breakdown & viva guide
├── docs/
│   └── screenshots/                      # Genuine application screenshots
│       ├── homepage.png
│       ├── feed.png
│       ├── search.png
│       ├── pet-details.png
│       ├── breeds.png
│       ├── adoption-application.png
│       ├── adopter-dashboard.png
│       ├── shelter-dashboard.png
│       ├── admin-dashboard.png
│       ├── login.png
│       └── register.png
└── src/
    ├── main/
    │   ├── java/com/petadoption/
    │   │   ├── dao/                      # Data Access Layer
    │   │   │   ├── DAO.java              # Generic CRUD interface DAO<T>
    │   │   │   ├── UserDAO.java / PetDAO.java / ApplicationDAO.java / AdoptionDAO.java
    │   │   │   └── impl/                 # JDBC DAO implementations with PreparedStatements
    │   │   ├── exception/                # Custom Exception Hierarchy
    │   │   │   ├── AdoptionConflictException.java
    │   │   │   ├── AuthenticationException.java
    │   │   │   ├── PetNotFoundException.java
    │   │   │   ├── ValidationException.java
    │   │   │   └── DatabaseException.java
    │   │   ├── filter/                   # Web Security Filters
    │   │   │   ├── AuthenticationFilter.java
    │   │   │   └── RoleAuthorizationFilter.java
    │   │   ├── model/                    # Domain Models & Entities
    │   │   │   ├── User.java (abstract)  # Admin, Shelter, Adopter subclasses
    │   │   │   ├── Pet.java
    │   │   │   ├── Application.java
    │   │   │   └── Message.java
    │   │   ├── service/                  # Business Logic Layer
    │   │   │   ├── PetServiceInterface.java / PetService.java
    │   │   │   ├── AdoptionServiceInterface.java / ApplicationService.java
    │   │   │   ├── NotificationService.java (polymorphic hierarchy)
    │   │   │   └── UserService.java / MessageService.java
    │   │   ├── servlet/                  # Jakarta Controllers
    │   │   │   ├── BaseServlet.java      # Base controller with helper routines
    │   │   │   ├── HomeServlet.java / FeedServlet.java / SearchServlet.java
    │   │   │   ├── PetServlet.java / PetDetailsServlet.java / BreedServlet.java
    │   │   │   ├── ApplicationServlet.java / MessageServlet.java
    │   │   │   └── LoginServlet.java / RegisterServlet.java / LogoutServlet.java
    │   │   ├── thread/                   # Concurrency & Multithreading
    │   │   │   ├── AdoptionApprovalLockManager.java (ReentrantLock)
    │   │   │   ├── AdoptionMetricsTracker.java (synchronized methods)
    │   │   │   ├── NotificationThreadPool.java (ExecutorService)
    │   │   │   └── SettingsCache.java (ConcurrentHashMap)
    │   │   └── util/                     # Utilities & Listeners
    │   │       ├── AppLifecycleListener.java (WebListener)
    │   │       ├── AuthTokenUtil.java (HMAC-SHA256 persistent tokens)
    │   │       ├── DBConnection.java / DBConnectionUtil.java (HikariCP pool)
    │   │       ├── PasswordUtil.java (salted SHA-256)
    │   │       └── Result.java (generic operation result Result<T>)
    │   ├── resources/
    │   │   └── db.properties             # Database connection settings
    │   └── webapp/
    │       ├── css/ & js/                # Stylesheets and frontend scripts
    │       ├── assets/                   # Media assets and icons
    │       └── WEB-INF/
    │           ├── web.xml               # Servlet container deployment descriptor
    │           └── jsp/                  # Modular JSP templates
    │               ├── common/           # Header, navbar, footer, alerts
    │               ├── auth/             # Login and registration views
    │               ├── pet/              # Pet listings, details, search, feed
    │               ├── adopter/          # Adopter dashboard and my-applications
    │               ├── shelter/          # Shelter dashboard and application review
    │               ├── admin/            # Admin dashboard and user management
    │               └── error/            # Custom 404, 500, and generic error pages
    └── test/java/com/petadoption/        # Automated JUnit 5 Test Suite (20 tests)
```

---

## 🗄️ Database Architecture & Portability

### Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ PETS : "shelter manages"
    USERS ||--o{ APPLICATIONS : "adopter submits"
    USERS ||--o{ APPLICATIONS : "shelter reviews"
    PETS ||--o{ APPLICATIONS : "receives"
    USERS ||--o{ MESSAGES : "sends"
    USERS ||--o{ MESSAGES : "receives"
    APPLICATIONS ||--o{ MESSAGES : "references"
    SETTINGS ||--|| SETTINGS : "key-value store"

    USERS {
        int id PK
        string name
        string email UK
        string password_hash
        string role "ADMIN | SHELTER | ADOPTER"
        string contact_info
        timestamp created_at
    }

    PETS {
        int id PK
        int shelter_id FK
        string name
        string type "Dog | Cat | Rabbit | Bird | Hamster | Turtle"
        string breed
        int age
        string location
        string description
        string photo_path
        string adoption_status "AVAILABLE | PENDING | ADOPTED"
        string approval_status "PENDING | APPROVED | REJECTED"
        timestamp created_at
    }

    APPLICATIONS {
        int id PK
        int pet_id FK
        int adopter_id FK
        int shelter_id FK
        string details
        string status "PENDING | APPROVED | REJECTED | CANCELLED"
        timestamp created_at
        timestamp updated_at
    }

    MESSAGES {
        int id PK
        int sender_id FK
        int receiver_id FK
        int application_id FK
        string content
        timestamp created_at
    }

    SETTINGS {
        string setting_key PK
        string setting_value
    }
```

### Dual-Database Portability Strategy
[`DBConnectionUtil`](src/main/java/com/petadoption/util/DBConnectionUtil.java) implements a resilient connection initialization strategy:

1. **Primary Database (MySQL 8.0+):**
   Reads `db.properties` and connects to `jdbc:mysql://localhost:3306/pet_adoption_db`.
2. **Automatic Embedded Fallback (H2 Engine):**
   If MySQL is not running or credentials differ, the connection manager automatically initializes an embedded H2 file database at `~/.petadoption/pet_adoption_db` with `AUTO_SERVER=TRUE;MODE=MySQL`. It automatically executes `schema.sql` and `data.sql` to create all tables and insert demo data.
3. **Zero-Configuration Evaluation:** Evaluators can inspect and run the project without having to install, configure, or start a local MySQL instance.

---

## 🔑 Demo Credentials

The platform is pre-seeded with test accounts across all roles. Both the credentials from `data.sql` and the login screen's one-click demo buttons are active:

### Seed Accounts (from `data.sql`):
| Role | Email Address | Password | Dashboard URL |
|---|---|---|---|
| **Platform Administrator** | `admin@petadoption.com` | `admin123` | `/admin/dashboard` |
| **Shelter 1 (Happy Tails)** | `shelter@happytails.org` | `shelter123` | `/shelter/dashboard` |
| **Shelter 2 (Paws & Claws)** | `contact@pawsandclaws.org` | `shelter123` | `/shelter/dashboard` |
| **Adopter 1 (John Doe)** | `john.doe@example.com` | `adopter123` | `/adopter/dashboard` |
| **Adopter 2 (Jane Smith)** | `jane.smith@example.com` | `adopter123` | `/adopter/dashboard` |

### One-Click UI Demo Buttons (on `/login` screen):
| Role | Email Address | Password |
|---|---|---|
| **Admin** | `admin@pawhaven.org` | `password` |
| **Shelter** | `shelter1@pawhaven.org` | `password` |
| **Adopter** | `jane.doe@example.com` | `password` |

---

## 🚀 Installation & Deployment Guide

### Prerequisites
- **JDK 17** or newer installed (`java -version`, `javac -version`)
- **Apache Tomcat 10.1+** installed (uses Jakarta EE namespace `jakarta.*`)
- **Apache Maven 3.8+** installed (`mvn -version`)
- **MySQL 8.0+** *(optional; embedded H2 fallback initializes automatically if MySQL is not running)*

---

### Step 1: Clone or Navigate to the Project Root

```powershell
# Open terminal in the project directory
cd "C:\path\to\pet-adoption-platform"
```

---

### Step 2: (Optional) Set Up MySQL Manually

If using a local MySQL server:
```sql
CREATE DATABASE pet_adoption_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Execute the schema and seed scripts:
```powershell
mysql -u root -p pet_adoption_db < schema.sql
mysql -u root -p pet_adoption_db < data.sql
```

Update `src/main/resources/db.properties` with your database credentials:
```properties
db.mode=mysql
db.url=jdbc:mysql://localhost:3306/pet_adoption_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_password
```

*(If MySQL is not configured, skip this step — the platform will automatically boot the embedded H2 file database.)*

---

### Step 3: Run the Automated Test Suite

Verify that all unit and integration tests pass:

```powershell
mvn test
```

Expected result:
```
[INFO] Results:
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### Step 4: Build the WAR File

Package the application:

```powershell
mvn clean package -DskipTests
```

This compiles all classes and produces the deployable artifact at:
```
target/pet-adoption-platform.war
```

---

### Step 5: Deploy to Apache Tomcat 10.1

1. Copy `pet-adoption-platform.war` into your Tomcat `webapps/` folder:
   ```powershell
   Copy-Item "target\pet-adoption-platform.war" -Destination "$env:CATALINA_HOME\webapps\pet-adoption-platform.war" -Force
   ```
2. Start Apache Tomcat:
   ```powershell
   & "$env:CATALINA_HOME\bin\catalina.bat" run
   ```
3. Open your browser and navigate to:
   - Root URL: [http://localhost:8080/](http://localhost:8080/) *(redirects automatically to the application)*
   - Direct Application URL: [http://localhost:8080/pet-adoption-platform/](http://localhost:8080/pet-adoption-platform/)
   - Pet Discovery Feed: [http://localhost:8080/pet-adoption-platform/feed](http://localhost:8080/pet-adoption-platform/feed)
   - Search & Listings: [http://localhost:8080/pet-adoption-platform/pets](http://localhost:8080/pet-adoption-platform/pets)
   - Breed Directory: [http://localhost:8080/pet-adoption-platform/breeds](http://localhost:8080/pet-adoption-platform/breeds)

---

## 🧪 Testing & Verification

The project includes an automated JUnit 5 test suite consisting of **6 test classes** and **20 test methods**, covering OOP, Generics, Concurrency, and Transactions:

```powershell
mvn test
```

### Verified Test Breakdown:
| Test Class | Methods | What is Tested |
|---|:---:|---|
| [`OOPAndPolymorphismTest`](src/test/java/com/petadoption/OOPAndPolymorphismTest.java) | 5 | Inheritance (`Admin`, `Shelter`, `Adopter`), dynamic dispatch of `getDashboardPath()` and `getPermissions()`, polymorphic `NotificationService` hierarchy. |
| [`ConcurrencyAndLockTest`](src/test/java/com/petadoption/ConcurrencyAndLockTest.java) | 3 | Asynchronous execution on `NotificationThreadPool`, per-pet serial locking in `AdoptionApprovalLockManager` (10 threads), synchronized telemetry in `AdoptionMetricsTracker` (20 threads). |
| [`CollectionsAndGenericsTest`](src/test/java/com/petadoption/CollectionsAndGenericsTest.java) | 3 | Generic `Result<T>` container, `Map<Integer, Pet>` ID lookups, `Map<String, List<Pet>>` species grouping, `PetComparator` sorting pipelines. |
| [`JdbcAndTransactionIntegrationTest`](src/test/java/com/petadoption/JdbcAndTransactionIntegrationTest.java) | 2 | Atomic adoption approval transaction (multi-table updates, competing application auto-rejection), transaction rollback upon simulated SQL failure. |
| [`MultiAnimalAndBreedTest`](src/test/java/com/petadoption/MultiAnimalAndBreedTest.java) | 4 | Verification of 6 species (Dog, Cat, Rabbit, Bird, Hamster, Turtle), dynamic breed catalogs, fallback image resolution. |
| [`AuthenticationAndSessionPersistenceTest`](src/test/java/com/petadoption/AuthenticationAndSessionPersistenceTest.java) | 3 | Salted SHA-256 password verification, persistent cookie HMAC-SHA256 signature validation, login role verification. |

**Result:** `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0` (100% Pass).

---

## 🔒 Security Considerations

The application implements defense-in-depth principles appropriate for an educational web project:

1. **SQL Injection Prevention:**
   - 100% of database interactions across all DAO classes use parameterized queries via `java.sql.PreparedStatement`.
   - Dynamic SQL string concatenation is strictly avoided.
2. **Password Hashing:**
   - [`PasswordUtil`](src/main/java/com/petadoption/util/PasswordUtil.java) hashes passwords using SHA-256 with 16-byte cryptographically secure random salts (`SecureRandom`), formatted as `Base64(salt)$Base64(hash)`.
3. **Persistent Token Security:**
   - Remember-me cookies (`paw_remember_token`) carry an HMAC-SHA256 signature generated with a server secret key to prevent client tampering.
4. **Declarative Access Control:**
   - [`AuthenticationFilter`](src/main/java/com/petadoption/filter/AuthenticationFilter.java) and [`RoleAuthorizationFilter`](src/main/java/com/petadoption/filter/RoleAuthorizationFilter.java) guard role-sensitive URLs (`/admin/*`, `/shelter/*`, `/adopter/*`).
5. **Architectural Limitations:**
   - For evaluation convenience, `PasswordUtil` includes backwards compatibility with plain-text demo passwords.
   - Production deployments should enforce HTTPS, add CSRF token filters for state-changing forms, and move server secrets into environment variables.

---

## 📚 Academic Rubric Alignment

PawHaven was developed to satisfy standard university Java evaluation rubrics across four primary categories. See [RUBRIC_MAPPING.md](RUBRIC_MAPPING.md) for detailed code-level mappings and 25+ viva voce questions.

| Rubric Category | Implemented Concepts | Key Files |
|---|---|---|
| **1. Problem Understanding & Solution Design** | Layered MVC architecture, normalized relational schema, multi-role workflows, documented sequence diagrams. | `schema.sql`, `data.sql`, `README.md` |
| **2. Core Java Concepts** | Abstract classes (`User`), inheritance (`Admin`, `Shelter`, `Adopter`), polymorphism (`NotificationService`), interfaces (`DAO<T>`, `PetServiceInterface`, `AdoptionServiceInterface`), custom exceptions (`AdoptionConflictException`), try-with-resources, collections (`Map`, `List`, Streams), multithreading (`AdoptionMetricsTracker`, `AdoptionApprovalLockManager`, `NotificationThreadPool`). | `com.petadoption.model.*`<br>`com.petadoption.service.*`<br>`com.petadoption.thread.*`<br>`com.petadoption.exception.*` |
| **3. Database Integration with JDBC** | HikariCP connection pooling, pure JDBC (no ORM), 100% PreparedStatements, clean ResultSet mapping, ACID transactions (`conn.setAutoCommit(false)`, `commit()`, `rollback()`), dedicated `AdoptionDAO`. | `com.petadoption.util.DBConnection`<br>`com.petadoption.dao.impl.*`<br>`ApplicationService.java` |
| **4. Servlets & Web Integration** | Jakarta Servlets on Tomcat 10.1, modular JSP + JSTL views, filter-based RBAC, persistent cookie authentication (`AuthTokenUtil`), multipart photo uploads, 3D CSS animation effects. | `com.petadoption.servlet.*`<br>`com.petadoption.filter.*`<br>`WEB-INF/web.xml`<br>`WEB-INF/jsp/*` |

---

## 🔮 Future Enhancements

- **Geospatial Shelter Mapping:** Integrating interactive maps to calculate distance between adopters and shelters based on postal code.
- **Real-Time WebSocket Messaging:** Replacing polling-based messaging with full-duplex WebSocket communication between shelters and applicants.
- **External SMTP Mail Server:** Connecting `NotificationThreadPool` to real SMTP providers (SendGrid / AWS SES) for outbound email delivery.
- **Shelter Donation Gateway:** Integrating Stripe or PayPal for processing monetary donations directly to vetted shelters.
