# Verdant — Online Art Exhibition & Acquisition Platform

A complete, production-grade Online Art Exhibition Platform built with **Java 21+**, **Spring Boot 3**, **Spring Data JPA**, **Spring Security**, and a lightweight, responsive **Vanilla HTML5/CSS3/JavaScript** frontend.

Designed with a minimal **green, black, and white** color palette and typography-first layout that places the artworks at the visual center.

---

## Key Features

1. **Role-Based Access Control (RBAC)**:
   - **Admin**: Full platform governance, live analytics computed from real database records, user account permissions, artwork moderation queue, exhibition scheduling & curation, transaction sales ledger, and platform announcements.
   - **Artist**: Studio catalog management, JPEG/PNG artwork uploads, direct pricing & discount percentages, exhibition submission tracking, secondary auction launching, and sales/payout ledger.
   - **Collector**: Private collection vault with provenance receipts, saved wishlist, real-time auction bidding, direct acquisitions, and internal price negotiations.

2. **Artwork Discovery & Gallery**:
   - High-resolution artwork display with responsive aspect ratio cards.
   - Real-time search by title, artist, or medium.
   - Multi-parameter filtering (category, price range, discounts only, availability).
   - Server-side sorting (newest, price ascending/descending, popularity).

3. **Virtual Curated Exhibitions**:
   - Curated thematic online exhibition halls (Active, Upcoming, and Past archives).
   - Curatorial statements, schedule timelines, and organized exhibition wall galleries.
   - Artist submission workflow with administrative moderation.

4. **Live & Scheduled Auctions**:
   - Real-time countdown clocks.
   - Strict server-side bid validation, minimum increments, and owner bidding prevention.
   - Automated background scheduler (`AuctionSchedulerService`) settling expired auctions, enforcing reserve prices, generating purchase records, and updating artwork ownership.

5. **Internal Messaging & Price Negotiation**:
   - Direct communication between collectors and artwork owners.
   - Formal price offer workflow (Pending, Accepted, Rejected, Purchased).
   - Instant unlocked checkout button for buyer upon artist accepting an offer.

6. **Secure Checkout & Provenance**:
   - Prevention of double-purchasing via transactional consistency and optimistic checks.
   - Clearly identified **simulated payment gateway** for demonstration.
   - Official Acquisition & Provenance Receipts with Order ID, Transaction Ref, Buyer, Seller, and settled amounts.

---

## Pre-Configured Demo Accounts

| Role | Email | Password | Dashboard URL |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@artexhibition.com` | `admin123` | [/admin-dashboard.html](http://localhost:8080/admin-dashboard.html) |
| **Artist** | `elena.rostova@art.com` | `password123` | [/artist-dashboard.html](http://localhost:8080/artist-dashboard.html) |
| **Artist** | `marcus.chen@art.com` | `password123` | [/artist-dashboard.html](http://localhost:8080/artist-dashboard.html) |
| **Collector** | `david.miller@art.com` | `password123` | [/collector-dashboard.html](http://localhost:8080/collector-dashboard.html) |
| **Collector** | `olivia.taylor@art.com` | `password123` | [/collector-dashboard.html](http://localhost:8080/collector-dashboard.html) |

*(Quick 1-click login autofill buttons are also provided directly on the Sign In page).*

---

## Quick Start & Running Locally

### Prerequisites
- **Java JDK 21** or later.

### 1. Build and Run with Embedded Maven
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

The application will start immediately at:
👉 **`http://localhost:8080`**

*(Zero setup required: An embedded file-backed H2 relational database is used by default with realistic sample artworks, exhibitions, auctions, and orders pre-seeded automatically on first startup).*

### 2. Building a Runnable JAR
```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/online-art-exhibition-1.0.0.jar
```

---

## Database Configuration

### Option A: Default Local H2 File Database
No configuration needed. Automatically creates database files at `./data/artexhibition.mv.db`.
H2 Web Console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/artexhibition`, Username: `sa`, Password: empty).

### Option B: Production PostgreSQL
To use a managed PostgreSQL database, set environment variables or run with the `postgres` Spring profile:

```bash
export SPRING_PROFILES_ACTIVE=postgres
export SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/artexhibition
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password
java -jar target/online-art-exhibition-1.0.0.jar
```

---

## 🔒 Security & Environment Variables

This project is hardened to prevent sensitive data, private credentials, and local runtime databases from leaking to GitHub.

### 1. Handling `.env` & Secrets
- **Template Provided**: `.env.example` contains documented configuration placeholders without sensitive secrets.
- **Local Secret File**: Create your own `.env` file locally:
  ```bash
  # Windows CMD / PowerShell
  copy .env.example .env

  # Linux / macOS
  cp .env.example .env
  ```
- **Protected Files**: `.gitignore` automatically blocks `.env`, `.env.*`, `application-local.yml`, `secret*.properties`, `*.jks`, `*.key`, `*.pem`, and cloud credentials from being tracked.

### 2. Runtime Storage & Databases
- `./data/` holds local H2 database files (`artexhibition.mv.db`). All `.db` and runtime state files are gitignored. The folder structure is preserved via `.gitkeep`.
- `./uploads/` holds uploaded artwork files and is gitignored, keeping local test images private.
- `./target/` contains compiled classes and JAR packages and is completely excluded.

### 3. Publishing to GitHub Safely
When initializing your Git repository:

```bash
# 1. Initialize git
git init

# 2. Check staged files to verify secrets are ignored
git status

# 3. Add and commit
git add .
git commit -m "Initial commit: Online Art Exhibition Platform"

# 4. Link to your GitHub repository and push
git remote add origin https://github.com/<your-username>/<your-repo-name>.git
git branch -M main
git push -u origin main
```

---

## Architecture Overview

```
src/main/java/com/artexhibition/
├── ArtExhibitionApplication.java       # Main entry point
├── config/                             # Security, MVC resource handler, Schedulers, Data seed
├── controller/                         # REST API endpoints
├── dto/                                # Request & Response transfer objects with validation
├── exception/                          # Global exception handler & custom exceptions
├── model/                              # Relational JPA entities
├── repository/                         # Spring Data JPA repositories with query methods
├── security/                           # Custom UserDetails, AuthManager, RBAC
└── service/                            # Transactional business logic, auctions, payments, storage

src/main/resources/
├── application.yml                     # Default configuration
├── application-postgres.yml            # PostgreSQL profile configuration
└── static/                             # Lightweight Vanilla HTML/CSS/JS frontend
    ├── css/style.css                   # Minimal green, black, white design system
    ├── js/                             # Modular JavaScript controllers
    └── *.html                          # Responsive HTML5 views
```
