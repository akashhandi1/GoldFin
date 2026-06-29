# 💛 GoldFin ERP

**Modern Gold Shop Management & Gold Loan Management System**

A full-stack, enterprise-style ERP for jewellery businesses: customers, inventory, sales & billing (GST invoices with PDF/QR), gold loans with auto-generated installment schedules, payments & receipts, expenses, dashboards, reports and audit logging.

| Layer | Stack |
|------|-------|
| **Backend** | Java 21 · Spring Boot 3.4 · Spring Security + JWT · Spring Data JPA / Hibernate · MySQL · Lombok · ModelMapper · OpenPDF · ZXing (QR/Barcode) · springdoc OpenAPI |
| **Frontend** | Angular 20 (standalone + signals) · Angular Material 3 · Bootstrap 5 · Chart.js · SweetAlert2 · Glassmorphism UI · Dark/Light theme |
| **Infra** | Maven · Docker · Docker Compose · MySQL 8 |

---

## 📁 Project structure

```
goldfin/
├── pom.xml                       # Backend Maven project
├── Dockerfile                    # Backend image (multi-stage)
├── docker-compose.yml            # mysql + backend + frontend
├── db/
│   ├── schema.sql                # Reference DDL (Hibernate also auto-creates)
│   └── sample-data.sql           # Optional demo rows
├── src/main/java/com/GoldFin/goldfin/
│   ├── config/                   # Security, OpenAPI, ModelMapper, auditing, data seeder
│   ├── security/                 # JWT service, filter, entry point, user details
│   ├── entity/                   # JPA entities
│   ├── enums/                    # Role, Purity, statuses, frequencies...
│   ├── repository/               # Spring Data repositories
│   ├── dto/                      # Request/response records (per module)
│   ├── service/                  # Business logic
│   ├── controller/               # REST controllers
│   ├── exception/                # Global exception handling
│   └── util/                     # PDF, QR/Barcode, security helpers
└── frontend/                     # Angular 20 application
    ├── package.json
    ├── proxy.conf.json           # Dev proxy -> http://localhost:8080
    └── src/app/
        ├── core/                 # auth, interceptor, guard, models, data services
        ├── layout/               # responsive shell (sidebar + topbar)
        ├── shared/               # reusable Chart.js component
        └── features/             # login, dashboard, customers, inventory, sales, loans, expenses, profile
```

---

## ✅ Prerequisites

Install these first:

- **Java 21** (JDK) — `java -version`
- **Maven** (or use the bundled `./mvnw` wrapper)
- **Node.js 20+** and **npm** — `node -v`
- **MySQL 8** running on `localhost:3306`
- (Optional) **Docker Desktop** if you prefer the one-command path

---

## 🚀 Quick start (the easy way — Docker)

From the project root (`goldfin/`):

```bash
docker compose up --build
```

This builds and starts MySQL, the backend and the frontend together. Then open:

- **App:** http://localhost:4200
- **Swagger:** http://localhost:8080/swagger-ui.html
- **Login:** `admin` / `Admin@123`

> First build downloads dependencies and can take a few minutes.

---

## 🛠️ Manual setup (run each part yourself)

### 1) Create the MySQL database

The app is configured to auto-create the database, but you can also create it explicitly:

```sql
CREATE DATABASE IF NOT EXISTS goldfin CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Default DB credentials used by the app (`src/main/resources/application.properties`):

```
url:      jdbc:mysql://localhost:3306/goldfin
username: root
password: root
```

➡️ **If your MySQL password is different**, edit `application.properties` (or set env vars
`SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`).

> You do **not** need to import `db/schema.sql` manually — with `ddl-auto=update`
> Hibernate creates and updates all tables on startup. The SQL files in `db/`
> are provided for reference and optional manual provisioning.

### 2) Run the backend

From the project root:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

On first startup the app **auto-seeds**:
- a default **admin** user → `admin` / `Admin@123`
- a few demo categories, items and customers

Backend runs at **http://localhost:8080**.
API docs (Swagger UI): **http://localhost:8080/swagger-ui.html**

### 3) Run the frontend

In a second terminal:

```bash
cd frontend
npm install
npm start
```

The dev server runs at **http://localhost:4200** and proxies `/api` calls to the
backend automatically (see `frontend/proxy.conf.json`), so there are no CORS issues.

Open http://localhost:4200 and log in with **admin / Admin@123**.

---

## 🔐 Roles

`ADMIN`, `OWNER`, `MANAGER`, `STAFF`, `ACCOUNTANT`, `VIEWER`.
Register more users from the API (`POST /api/auth/register`) or extend the UI.
Audit-log access is restricted to `ADMIN`/`OWNER`.

---

## 🧭 Module guide

| Module | What you can do | Key endpoints |
|--------|-----------------|---------------|
| **Auth** | Login, register, refresh token, profile, change/forgot/reset password | `/api/auth/**` |
| **Dashboard** | KPIs (today's sales/loans/collections/profit), charts, alerts | `/api/dashboard/summary` |
| **Customers** | CRUD, search, recent, birthdays, ledger (bills + loans) | `/api/customers/**` |
| **Inventory** | Categories + items, SKU/barcode/QR, low-stock alerts, stock summary | `/api/inventory/**`, `/api/categories/**` |
| **Sales / Billing** | Create bills, auto GST + making charges + old-gold, invoice PDF, cancel | `/api/sales/**` |
| **Gold Loans** | Create loan, **auto installment schedule**, payments, receipts, release, alerts | `/api/loans/**` |
| **Expenses** | Daily expenses with categories, monthly summary | `/api/expenses/**` |
| **Reports** | Sales, collection, interest, expense, GST, profit, outstanding | `/api/reports/**` |
| **Audit** | Who did what, when, from which IP (ADMIN/OWNER) | `/api/audit` |

### How the gold-loan schedule works
When you create a loan you choose a **frequency** (Weekly / Fortnightly / Monthly /
Quarterly / **Custom days**) and a **duration**. The system generates installments,
each with principal, interest (reducing-balance, based on the monthly interest %),
total due and a due date. Payments are allocated to penalty → interest → principal,
installments are marked paid, and a PDF receipt is produced. When the outstanding
hits zero you can **Release** the gold (generates a release certificate number).

---

## 📦 Building for production

```bash
# Backend JAR
./mvnw clean package           # -> target/goldfin-0.0.1-SNAPSHOT.jar
java -jar target/goldfin-0.0.1-SNAPSHOT.jar

# Frontend bundle
cd frontend && npm run build   # -> frontend/dist/goldfin/browser
```

Serve the frontend `dist` with any static web server (or the provided
`frontend/Dockerfile` + nginx), pointing `/api` to the backend.

---

## 🗄️ Data model (ER overview)

```
users                                   audit_logs
customers ──< bills ──< bill_items >── jewellery_items >── categories (self-ref parent)
customers ──< gold_loans ──< loan_installments
                        └──< loan_payments
expenses
```

- A **customer** has many **bills** and many **gold_loans**.
- A **bill** has many **bill_items**; each item may reference a **jewellery_item** (stock is decremented on sale, restored on cancel).
- A **gold_loan** has many **loan_installments** and many **loan_payments**.
- **categories** support sub-categories via a self-referencing `parent_id`.

Full DDL with indexes & foreign keys: [`db/schema.sql`](db/schema.sql).

---

## ⚙️ Configuration reference (`application.properties`)

| Key | Default | Notes |
|-----|---------|-------|
| `server.port` | `8080` | Backend port |
| `spring.datasource.*` | `localhost:3306/goldfin`, root/root | DB connection |
| `spring.jpa.hibernate.ddl-auto` | `update` | Auto-create/update schema |
| `goldfin.security.jwt.secret` | (Base64) | **Change in production** |
| `goldfin.security.jwt.access-token-expiration-ms` | `3600000` (1h) | Access token TTL |
| `goldfin.security.jwt.refresh-token-expiration-ms` | `604800000` (7d) | Refresh token TTL |
| `goldfin.seed.admin.*` | admin / Admin@123 | First admin user |
| `spring.mail.*` | empty | Fill to enable real emails (otherwise logged) |

---

## 🧩 Troubleshooting

- **`Access denied for user 'root'`** → set the correct DB password in `application.properties` or env vars.
- **Port already in use** → change `server.port` (backend) or run `npm start -- --port 4300` (frontend).
- **Frontend can't reach API** → ensure the backend is on `:8080`; the dev proxy (`proxy.conf.json`) forwards `/api`.
- **401 on every call** → token expired; just log in again (the app auto-logs-out on 401).
- **`npm install` peer warnings** → safe to ignore for this stack.
- **Java version** → must be 21 (`java -version`); the Maven build targets 21.

---

## 📜 License

MIT — provided as an educational / starter enterprise project. Replace the JWT
secret, DB credentials and mail settings before any real deployment.
