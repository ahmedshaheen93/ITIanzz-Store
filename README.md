<p align="center">
  <img src="src/main/webapp/images/iti-logo.png" alt="ITI logo" height="90"/>
</p>

<h1 align="center">ITIanzz Store</h1>

<p align="center">
  A full-stack e-commerce web application built with Java EE (Servlets &amp; JSP), Hibernate/JPA and Oracle DB,
  developed as a project at the <a href="http://jets.iti.gov.eg">Information Technology Institute (ITI) – JETS</a>.
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-11-orange?logo=openjdk"/>
  <img alt="Java EE" src="https://img.shields.io/badge/Java%20EE-8-blue"/>
  <img alt="Hibernate" src="https://img.shields.io/badge/Hibernate-5.4-59666C?logo=hibernate"/>
  <img alt="Oracle" src="https://img.shields.io/badge/Oracle-XE-F80000?logo=oracle"/>
  <img alt="Tomcat" src="https://img.shields.io/badge/Tomcat-9-F8DC75?logo=apachetomcat"/>
  <img alt="Bootstrap" src="https://img.shields.io/badge/Bootstrap-4.4-7952B3?logo=bootstrap"/>
  <img alt="Maven" src="https://img.shields.io/badge/Maven-WAR-C71A36?logo=apachemaven"/>
  <img alt="License" src="https://img.shields.io/badge/License-GPLv3-green"/>
</p>

<p align="center">
  <img src="src/main/webapp/images/home/home-store.jpg" alt="ITIanzz Store" width="80%"/>
</p>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Domain Model](#domain-model)
- [Routes](#routes)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Contributors](#contributors)
- [License](#license)

---

## Overview

**ITIanzz Store** is an online store with two kinds of users:

- **Customers** browse and search products, manage a cart, place orders paid from their account balance,
  top up their balance with scratch cards, write product reviews and send feedback.
- **Admins** manage products and categories, view customers and their orders, approve balance top-up
  requests, promote users to admin and read customer feedback.

The app is a classic MVC web application: servlets act as controllers, JSP pages (with JSTL and custom tag
libraries) render views, and a service/repository layer talks to the database through JPA (Hibernate).

<p align="center">
  <img src="src/main/webapp/images/home/slider/slider1.jpg" alt="Slider 1" width="32%"/>
  <img src="src/main/webapp/images/home/slider/slider2.jpg" alt="Slider 2" width="32%"/>
  <img src="src/main/webapp/images/home/slider/slider3.jpg" alt="Slider 3" width="32%"/>
</p>

---

## Features

### Customer

| Feature | Description |
|---|---|
| Registration & login | Server-side validated sign-up (name, email uniqueness, Egyptian phone format, strong password, birth date, address). "Remember me" via cookie. |
| Forgot password | Generates a random password and emails it to the user. |
| Browse & search | Product listing, product details page, search by name / category / price. |
| Shopping cart | Client-side cart stored in `localStorage`, checked out as one order. |
| Orders | Checkout validates stock quantity and the user's balance before the order is placed. |
| Balance top-up | Request an amount; after admin approval a one-time scratch-card link is emailed and credits the balance when opened. |
| Reviews | Rate (stars) and review products. |
| Profile | View and update profile, including a profile picture. |
| Feedback | Contact form that stores messages for admins. |

### Admin

| Feature | Description |
|---|---|
| Product management | Add, update and soft-delete products with multiple images, buy/sell price, quantity, manufacturing/expiration dates. |
| Categories | Create categories and assign products to many categories. |
| Customers | List customers, view each user's info and order history, promote a user to admin. |
| Scratch-card requests | Review and approve customers' balance requests. |
| Feedbacks | Read messages sent from the feedback form. |
| Store settings | Store name, logo, contact info, social links and home-page slider text are loaded from the `STORE` table. |

> On first start-up, if no admin exists, a default admin `admin@store.com` is created. Its password is
> taken from `ITI_STORE_ADMIN_PASSWORD`; if that is not set, a random password is generated and written
> to the server log. Change it after your first login.

---

## Screenshots

### Storefront

<p align="center">
  <img src="docs/screenshots/home.jpg" alt="Home page" width="49%"/>
  <img src="docs/screenshots/home-featured.jpg" alt="Featured product categories" width="49%"/>
</p>
<p align="center"><em>Home page slider and featured categories</em></p>

<p align="center">
  <img src="docs/screenshots/products.jpg" alt="Product catalog" width="49%"/>
  <img src="docs/screenshots/view-product.jpg" alt="Product details" width="49%"/>
</p>
<p align="center"><em>Catalog with filters (category, price, keyword) and the product details page</em></p>

<p align="center">
  <img src="docs/screenshots/cart.jpg" alt="Shopping cart" width="49%"/>
  <img src="docs/screenshots/view-profile.jpg" alt="User profile" width="49%"/>
</p>
<p align="center"><em>Shopping cart and the user profile with balance and orders</em></p>

### Authentication

<p align="center">
  <img src="docs/screenshots/login.jpg" alt="Login" width="49%"/>
  <img src="docs/screenshots/registration.jpg" alt="Registration" width="49%"/>
</p>
<p align="center"><em>Login and registration</em></p>

### Admin

<p align="center">
  <img src="docs/screenshots/add-product.jpg" alt="Add product" width="49%"/>
  <img src="docs/screenshots/update-product.jpg" alt="Update product" width="49%"/>
</p>
<p align="center"><em>Adding and updating products</em></p>

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 11 |
| Web | Java EE 8 — Servlets 4.0, JSP, JSTL 1.2, custom TLDs, Servlet Filters |
| Persistence | JPA 2.2 with Hibernate 5.4 |
| Database | Oracle Database XE (`ojdbc6`); MySQL connector also on the classpath |
| Security | BCrypt password hashing (`spring-security-crypto`), session + cookie auth, role-based filters |
| Mail | JavaMail over any SMTP server (Mailpit in Docker) |
| JSON | Gson (AJAX endpoints) |
| Front end | Bootstrap 4.4, jQuery / jQuery UI, Font Awesome, vanilla JS |
| Build & deploy | Maven (WAR), `tomcat7-maven-plugin` for deployment to Tomcat |

---

## Architecture

```mermaid
flowchart LR
    B[Browser<br/>JSP + Bootstrap + JS] -->|HTTP| F

    subgraph Tomcat["Tomcat (iti-store.war)"]
        F[Filters<br/>AuthFilter · AdminFilter · RegistrationFilter] --> C[Servlet Controllers]
        C --> V[JSP Views<br/>JSTL · custom tags]
        C --> S[Services<br/>singletons in ServletContext]
        S --> R[Repositories<br/>CrudImpl&lt;T&gt;]
        R --> EM[JPA EntityManager<br/>Hibernate]
        S --> M[MailService<br/>JavaMail SMTP]
    end

    EM --> DB[(Oracle XE)]
    C -->|uploads| FS[(~/iti-store/images)]
```

- **`ContextListener`** creates every service singleton at start-up and stores it in the `ServletContext`.
  It also loads the store info and makes sure an admin user exists.
- **`AuthFilter`** (`/*`) lets public pages through, restores a session from the `email` cookie,
  and redirects everything else to `/login`.
- **`AdminFilter`** protects admin-only routes and requires `ADMIN_ROLE`.
- **`RegistrationFilter`** validates the sign-up form with regular expressions before it reaches the controller.
- **DTOs and mappers** (`model/dto`, `utilty/*Mapper`) keep JPA entities out of the views.

---

## Domain Model

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ SCRATCH_CARD_REQUESTS : requests
    USERS |o--o| IMAGES : avatar
    ORDERS ||--|{ PURCHASES : contains
    PRODUCTS ||--o{ PURCHASES : "sold in"
    PRODUCTS ||--o{ REVIEWS : has
    PRODUCTS }o--o{ CATEGORIES : "belongs to"
    PRODUCTS ||--o{ IMAGES : gallery
    PRODUCTS |o--o| IMAGES : "primary image"
    SCRATCH_CARD_REQUESTS |o--o| SCRATCH_CARDS : "approved as"
    STORE |o--o| IMAGES : logo

    USERS {
        Long userId PK
        String firstName
        String lastName
        String email
        String password "BCrypt"
        Role role "CUSTOMER_ROLE | ADMIN_ROLE"
        double balance
        LocalDate birthDate
        Address address "embedded"
    }
    PRODUCTS {
        Long productId PK
        String productName
        String description
        int quantity
        Double buyPrice
        Double sellPrice
        boolean deleted
    }
    ORDERS {
        Long orderId PK
        LocalDateTime orderTimestamp
    }
    PURCHASES {
        Long orderId PK
        Long productId PK
        int quantity
        double productBuyPrice
    }
    SCRATCH_CARDS {
        Long scratchCardId PK
        String cardNumber
        double cardAmount
        boolean valid
    }
```

Other tables: `CATEGORIES`, `REVIEWS` (stars, message, time), `FEEDBACKS`, `IMAGES` (name, type, path),
`SCRATCH_CARD_REQUESTS` (amount, approved, request/approval time) and `STORE` (store settings).

### Balance top-up flow

```mermaid
sequenceDiagram
    actor C as Customer
    actor A as Admin
    participant App as ITIanzz Store
    participant Mail as SMTP

    C->>App: POST /scratchCardRequest (amount)
    A->>App: Approve request
    App->>App: Create ScratchCard (unique number, valid=true)
    App->>Mail: Send one-time link /scratchCard?number=...
    Mail-->>C: Email with link
    C->>App: GET /scratchCard?number=...
    App->>App: Add amount to balance, mark card invalid
```

---

## Routes

| Path | Access | Purpose |
|---|---|---|
| `/`, `/home`, `/index` | Public | Home page with slider and featured products |
| `/products`, `/view-product`, `/searchForProduct` | Public | Catalog, product details, search |
| `/cart` | Public | Shopping cart |
| `/login`, `/logout`, `/registration`, `/forgetPassword` | Public | Authentication |
| `/about`, `/feedback`, `/error` | Public | Static/info pages and contact form |
| `/orders` | Customer | Place an order / order history |
| `/reviewProduct` | Customer | Add a product review |
| `/view-profile`, `/update-profile` | Customer | Profile |
| `/scratchCard` | Customer | Redeem a scratch card |
| `/images` | Customer | Serve uploaded images |
| `/addProduct`, `/update-product`, `/deleteProduct`, `/newCategory` | Admin | Catalog management |
| `/customers`, `/userInfo`, `/make-as-admin` | Admin | Customer management |
| `/scratchCardRequest` | Admin | Approve balance requests |
| `/feedbacks`, `/store` | Admin | Feedback inbox, store info |

---

## Getting Started

### Quick start with Docker

Runs Tomcat 9 and Oracle XE 21 with no local setup:

```bash
cp .env.example .env      # set ORACLE_PASSWORD, DB_PASSWORD and ITI_STORE_SECRET
docker compose up --build
```

Open http://localhost:8080/iti-store. The first start takes a few minutes while Oracle initialises.
Tables are created automatically (`DDL_AUTO=update`). Log in as `admin@store.com` with
`ITI_STORE_ADMIN_PASSWORD`, or with the generated password printed in the app log.
Emails sent by the app (password reset links, scratch cards) are caught by the bundled
[Mailpit](https://mailpit.axllent.org) and shown at http://localhost:8025; none reach real inboxes.
To deliver real mail, set `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD` and `MAIL_FROM`
in `.env` (see `.env.example`) and run `docker compose up -d app`.

### Prerequisites

- JDK 11+
- Maven 3.6+
- Apache Tomcat 9 (Servlet 4.0)
- Oracle Database XE (or any Oracle instance)

### 1. Database

Create the schema user expected by `src/main/resources/META-INF/persistence.xml`:

```sql
CREATE USER ITISTORE IDENTIFIED BY ITISTORE;
GRANT CONNECT, RESOURCE, UNLIMITED TABLESPACE TO ITISTORE;
```

The default connection is `localhost:1521`, service `XE`. Edit `persistence.xml` to change it.

> `hibernate.hbm2ddl.auto` is set to `none`, so Hibernate does **not** create tables.
> For a fresh database, set it to `update` once to generate the schema from the entities, then set it back.
> The app also expects one row in the `STORE` table for the store name, logo and contact info.

### 2. Local folders

The app reads and writes files under your home directory:

```bash
mkdir -p ~/iti-store/images                         # uploaded product & profile images
```

Emails (password reset, scratch cards) go through the SMTP server set in these environment
variables (or JVM system properties of the same name):

| Variable | Default | Purpose |
|---|---|---|
| `ITI_STORE_SMTP_HOST` | – | SMTP server, e.g. `smtp.gmail.com` |
| `ITI_STORE_SMTP_PORT` | `587` | `465` switches to implicit TLS |
| `ITI_STORE_SMTP_USER` | – | Login; leave empty for servers without authentication (e.g. Mailpit) |
| `ITI_STORE_SMTP_PASSWORD` | – | Password or app password |
| `ITI_STORE_SMTP_STARTTLS` | `true` | Use STARTTLS when the server offers it |
| `ITI_STORE_MAIL_FROM` | the SMTP user | Sender address |

If `ITI_STORE_SMTP_HOST` is not set, the original setup is used: `smtp.mail.yahoo.com:587` with the
password read from `~/iti-store/credential`.

### 3. Build

```bash
mvn clean package
```

This produces `target/iti-store.war`.

### 4. Deploy

**Option A — copy the WAR**: drop `target/iti-store.war` into Tomcat's `webapps/` folder.

**Option B — Maven plugin**: add a server with id `TomcatServer` to `~/.m2/settings.xml`:

```xml
<servers>
  <server>
    <id>TomcatServer</id>
    <username>tomcat-manager-user</username>
    <password>tomcat-manager-password</password>
  </server>
</servers>
```

Then deploy to the Tomcat manager at `http://localhost:8088/manager/text`:

```bash
mvn tomcat7:deploy     # first time
mvn tomcat7:redeploy   # later
```

Open **http://localhost:8088/iti-store** and log in as `admin@store.com` / `admin`.

---

## Project Structure

```text
ITIanzz-Store
├── pom.xml
└── src/main
    ├── java/eg/gov/iti/jets
    │   ├── config              # ConnectionToDB (EntityManager), ContextListener
    │   │   └── filter          # AuthFilter, AdminFilter, RegistrationFilter
    │   ├── controller          # Servlets: home, login, about, feedback, images, ...
    │   │   ├── order           # Cart, Orders
    │   │   ├── product         # Add / update / delete / view / search products, categories
    │   │   ├── scratchcard     # Scratch cards & balance requests
    │   │   └── user            # Registration, profile, customers, make-admin, forgot password
    │   ├── exception           # Domain exceptions (balance, stock, user not found, ...)
    │   ├── model               # JPA entities + Role enum
    │   │   └── dto             # DTOs exposed to the views
    │   ├── repository          # Repository interfaces + generic Crud<T>
    │   │   └── impl            # JPA implementations
    │   ├── service             # Service interfaces
    │   │   └── impl            # Singleton service implementations
    │   ├── tlds                # Custom JSP tag handlers
    │   └── utilty              # Mappers, cookie helper, random password, validation
    ├── resources/META-INF
    │   └── persistence.xml     # JPA / Oracle configuration
    └── webapp
        ├── WEB-INF             # web.xml, custom .tld files
        ├── includes            # head / header / footer fragments
        ├── images, fonts, styles, scripts
        └── *.jsp               # Views
```

---

## Contributors

Built by an ITI JETS team:

- [Ahmed Shaheen](https://github.com/ahmedshaheen93)
- Ahmed Aboulroos (Amin)
- [Noura Adel](https://github.com/NourAdel98)
- Amr Elbaz
- Abeer

---

## License

This project is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).
