# Tech Support Ticket System — Full Stack

React.js frontend + Spring Boot backend + MySQL database.

```
ticket-system-full/
├── src/        ← Spring Boot backend (port 8080)
├── frontend/   ← React.js frontend (port 3000)
└── pom.xml
```

---

## Prerequisites

- Java 17+ & Maven 3.8+
- Node.js 18+ & npm
- MySQL 8.0+

---

## 1. MySQL Setup

```sql
CREATE DATABASE ticketdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ticketuser'@'localhost' IDENTIFIED BY 'yourpassword';
GRANT ALL PRIVILEGES ON ticketdb.* TO 'ticketuser'@'localhost';
FLUSH PRIVILEGES;
```

---

## 2. Backend Setup

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.username=ticketuser
spring.datasource.password=yourpassword
```

```bash
mvn spring-boot:run
# → http://localhost:8080
# → Swagger: http://localhost:8080/swagger-ui.html
```

---

## 3. Frontend Setup

```bash
cd frontend
npm install
npm start
# → http://localhost:3000
```

---

## Test Accounts (auto-seeded)

| Email                   | Password    | Role       |
|-------------------------|-------------|------------|
| admin@company.com       | password123 | ADMIN      |
| tech@company.com        | password123 | TECHNICIAN |
| employee@company.com    | password123 | USER       |

---

## How JWT Works End-to-End

1. Login → backend returns `{ token, name, role }`
2. React stores token in localStorage, attached to every Axios request via interceptor
3. `JwtAuthFilter` validates token on every API call
4. `@PreAuthorize` enforces role-based access on individual endpoints
5. Token expiry → Axios interceptor auto-redirects to `/login`

---

## Frontend Pages

| Route | Role | Description |
|---|---|---|
| `/dashboard` | All | Stats + recent tickets |
| `/tickets/new` | All | Submit a ticket |
| `/tickets/mine` | All | Your tickets (paginated) |
| `/tickets/:id` | All* | Detail + assign/status actions |
| `/tickets/all` | Tech/Admin | Filterable full list |
| `/tickets/unassigned` | Tech/Admin | Unassigned pool |
| `/admin/users` | Admin | Enable/disable users |

---

## Common Issues

**Unknown database 'ticketdb'** → Run the CREATE DATABASE SQL above first.

**CORS error in browser** → Ensure backend is running on port 8080.

**Emails not sending** → Gmail requires an App Password (Google Account → Security → App Passwords).
