# MediCare Pharmacy 💊

MediCare Pharmacy is a production-grade, distributed **Pharmacy Management and Medicine Delivery Platform** built using a **Java Microservices Architecture** (Spring Boot 3, Spring Cloud) and a **React/TypeScript** frontend. It simulates modern pharmacy portals like Apollo Pharmacy.

---

## 🚀 Key Architectural Patterns
- **Database-per-Service**: 8 isolated MySQL databases (and Redis caching) to guarantee service autonomy.
- **API Gateway Routing**: Single endpoint access pre-filtering incoming JSON Web Tokens (JWT) and mutating requests to forward user context headers.
- **Asynchronous Event-Driven Architecture**: Managed by an Apache Kafka broker for stock reservation and dispatching notifications.
- **Distributed Caching**: Redis-backed shopping cart cache with write-through sync to MySQL.
- **Containerized Deployment**: Multi-container Docker Compose.

---

## 🛠 Tech Stack
- **Backend**: Java 17, Spring Boot 3.2.x, Spring Cloud (Eureka, Gateway, Feign), Spring Security, Hibernate, Maven.
- **Infrastructure**: MySQL 8.0, Redis Cache, Apache Kafka, Docker & Docker Compose.
- **Frontend**: React.js, TypeScript, Tailwind CSS, Axios, Lucide Icons, Vite.
- **Testing**: JUnit 5, Mockito.

---

## 🌐 System Port Assignments

| Port | Service Name | Purpose | Database |
| :--- | :--- | :--- | :--- |
| **8761** | `eureka-server` | Service Registry & Discovery | None |
| **8080** | `api-gateway` | Spring Cloud Gateway, Routing, CORS, JWT Pre-filtering | None |
| **8081** | `auth-service` | Login, Registration, JWT issuing & validate | `medicare_auth` |
| **8082** | `user-service` | Profile management (Customer/Admin/Pharmacist/Delivery) | `medicare_user` |
| **8083** | `medicine-service` | Medicine catalogs, Brands, Categories, Search | `medicare_medicine` |
| **8084** | `inventory-service` | Stock level tracking, updates, low-stock warnings | `medicare_inventory` |
| **8085** | `cart-service` | Shopping cart operations, cached in Redis | `medicare_cart` / Redis |
| **8086** | `order-service` | Order placement, state machine, delivery assignments | `medicare_order` |
| **8087** | `prescription-service`| Upload prescription, Pharmacist approval workflow | `medicare_prescription` |
| **8088** | `notification-service`| Listens to Kafka; dispatches simulated emails/SMS | `medicare_notification` |
| **3000** | `medicare-ui` | React/TypeScript Frontend (Vite) | None (REST Client) |

---

## ⚡ Asynchronous Event Flow (Kafka Topics)

```
[Order Placement]
      │
      ▼
(order-placed-topic)
      │
      ├──► [Inventory Service] ──► Reserves stock
      │
      └──► [Notification Service] ──► Dispatches order confirmation email
```

```
[Prescription Verification]
      │
      ▼
(prescription-verified-topic)
      │
      ├──► [Order Service] ──► Transitions order state (PENDING_PRESCRIPTION ➔ PLACED)
      │
      └──► [Notification Service] ──► Sends approval/rejection email to customer
```

---

## 📂 Project Directory Structure

```
medicare-pharmacy/
├─ pom.xml                  # Parent POM managing dependencies
├─ init.sql                 # Seeds all MySQL database schemas
├─ docker-compose.yml       # Combines DB, Redis, Kafka, and services
├─ eureka-server/           # Service discovery registry
├─ api-gateway/             # Central gateway pre-filtering JWT claims
├─ auth-service/            # Authentication & registration manager
├─ user-service/            # User profile manager
├─ medicine-service/        # Drug catalog list & categories CRUD
├─ inventory-service/       # Stock balances manager (Kafka consumer)
├─ cart-service/            # Cart logic (Redis client)
├─ order-service/           # Order placement & state transitions (Kafka publisher/consumer)
├─ prescription-service/    # Uploads, local storage & approval flow (Kafka publisher)
├─ notification-service/    # Logger simulator (Kafka consumer)
└─ medicare-ui/             # React/TypeScript Tailwind App (Vite scaffolded)
```

---

## 📦 API Endpoint Reference

### 🔐 Authentication Service (`/api/v1/auth`)
* `POST /register`: Registers credentials and spawns profile downstream in `user-service`.
* `POST /login`: Validates password and returns signed JWT (subject=email, claim: id, role).
* `GET /validate?token=...`: Checks token validity.

### 🛍 Cart Service (`/api/v1/cart`)
* `GET /`: Returns customer cart contents (Cached in Redis).
* `POST /add?medicineId=...&quantity=...`: Appends item, evicts cache.
* `PUT /update?medicineId=...&quantity=...`: Adjusts quantity, evicts cache.
* `DELETE /clear`: Resets user cart.

### 📋 Prescription Service (`/api/v1/prescriptions`)
* `POST /upload` (Multipart): Saves file to disk, returns imageUrl.
* `PUT /{id}/verify`: (Pharmacist) Approves or Rejects Rx, emits `prescription-verified-topic` event.
* `GET /pending`: Lists all items requiring review.

### 📦 Order Service (`/api/v1/orders`)
* `POST /checkout`: Submits order, locks details, clears cart.
* `PUT /{id}/approve`: (Pharmacist) transition order status.
* `PUT /{id}/delivery/assign?partnerId=...`: Assigns delivery partner.
* `PUT /{id}/delivery/status?status=...`: (Delivery) Sets status to `SHIPPED` or `DELIVERED`.

---

## ⚙️ Running Locally (Setup Guide)

### 1. Fire up Infrastructure (Docker)
In the root directory, run the database, redis, and kafka broker containers:
```bash
docker-compose up -d db redis kafka
```
*(Wait 10-15 seconds for MySQL to read `init.sql` and configure the 8 schemas).*

### 2. Compile & Run Backend Services
Compile the Maven parent module:
```bash
mvn clean package -DskipTests
```
You can run each service individually or run them in containers:
```bash
docker-compose up -d --build
```
*(Alternatively, boot them inside your IDE using Spring Boot run configurations).*

### 3. Launch Frontend Dashboard
Navigate to the UI directory:
```bash
cd medicare-ui
npm install
npm run dev
```
Open [http://localhost:3000](http://localhost:3000) (or the port specified by Vite).

---

## 🎨 Dual Mode Frontend Dashboard (Recruiter Showcase)
The React dashboard comes with a **Demo / Live API** switch:
- **Demo Mode**: Simulates all roles (Admin, Pharmacist, Logistics, Customer) client-side. You can click around, upload mock prescriptions, approve them, assign delivery drivers, and see charts instantly.
- **Live API Mode**: Attempts to interact with the API Gateway at `http://localhost:8080` using standard headers for portfolio demonstration.
