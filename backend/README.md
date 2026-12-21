# Flower shop backend

Spring Boot API for one flower shop. Customers order without an account and pay cash on delivery.
One admin and the staff manage the shop.

New to the project? Start with the [development guide](../docs/DEVELOPMENT.html).

More details: [BACKEND.html](../docs/BACKEND.html) explains every endpoint, [BACKEND-LOGIC.html](docs/BACKEND-LOGIC.html) shows how the files connect, and [DATABASE.html](../docs/DATABASE.html) shows the tables and the create table SQL.

## Contents

1. [How the backend works](#how-the-backend-works)
2. [Technologies](#technologies)
3. [Important techniques](#important-techniques)
4. [What you need](#what-you-need) and [first start](#first-start)
5. [Swagger](#swagger-see-and-try-all-endpoints), [login](#login) and [roles](#roles)
6. [Author and dates](#author-and-dates), [error messages](#error-messages) and [logs, health check and alerts](#logs-health-check-and-alerts)
7. [Tests](#tests), [folders](#folders) and [database files](#database-files)
8. [Add a new endpoint](#add-a-new-endpoint), [common problems](#common-problems) and [before going online](#before-going-online)

## How the backend works

The backend is one Spring Boot program. It receives requests, applies the shop rules and answers with JSON.

```
Website, Swagger or Postman
        |
        v
Spring Security    Is the token valid? Is the role allowed?     no -> 401 or 403
        |
        v
Rate limit         Too many logins, orders or tracking requests?   yes -> 429
        |
        v
Controller         Reads the URL and JSON, and checks the fields   wrong -> 400
        |
        v
Service            Applies the shop rules                          refused -> 409
        |
        +--> Redis          short copies of shop data, sold-out marks
        +--> Repository --> PostgreSQL     the real data
        +--> uploads/       photos
        |
        v
JSON answer
```

**Example: a customer orders one plant**

1. `StoreOrderController` receives the order and checks that no field is empty.
2. `StoreOrderService` asks Redis if the plant is already marked as sold out. If it is, the customer gets a fast answer.
3. `CheckoutService` starts one database transaction. It reads the real prices, calculates the total and takes the stock.
4. It saves the customer, the order, the history and the stock record together.
5. If any step fails, PostgreSQL undoes everything. There is never half an order.

There are 51 API endpoints: `/api/store/...` is open to customers, and `/api/admin/...` needs a login.

## Technologies

The versions are the ones in use now. Spring Boot chooses most of them, so they always fit together.
The libraries are listed in [pom.xml](pom.xml).

### Base

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| Java | 17 | The programming language | All backend code |
| Spring Boot | 4.2.0 | Starts and configures a Spring program with little setup | The base of the whole backend |
| Spring Framework | 7.1.0 | Creates the objects and connects them | Controllers, services and transactions |
| Maven | 3.9.11 | Downloads libraries, builds and tests | `mvnw.cmd` downloads Maven itself, so you do not install it |

### Web API

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| Spring Web MVC | 7.1.0 | Connects a URL to a Java method | All REST endpoints |
| Tomcat | 11.0.27 | The web server inside the program | Listens on port 8080. No separate installation |
| Jackson | 3.1.8 | Changes Java objects to JSON and back | Every request and answer |
| Hibernate Validator | 9.1.6 | Checks fields with rules such as `@NotBlank` | Empty, too long or wrong fields. Its messages are in Khmer |

### Database

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| PostgreSQL | 18 on this computer | The database | All real data: products, orders, customers and accounts |
| PostgreSQL JDBC driver | 42.7.14 | Lets Java talk to PostgreSQL | Every database connection |
| HikariCP | 7.1.0 | Keeps some connections open and shares them | Faster requests, because opening a connection is slow |
| Spring Data JPA | 4.2.0 | Creates common queries from method names, and runs the queries in `@Query` | All `...Repository` files. The product and customer lists use `@Query` with SQL, because each row combines several tables |
| Hibernate | 7.4.15 | Connects a Java class to a table | All entities, such as `Product` and `Order` |
| Flyway | 12.11.0 | Runs the SQL files in order, each one only once | Creates and updates the tables |

### Security

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| Spring Security | 7.2.0 | Protects URLs and checks logins | Login, roles, 401 and 403 |
| OAuth2 Resource Server | 7.2.0 | The part of Spring Security that checks Bearer tokens | Reads and checks the JWT. No outside login service is used |
| Nimbus JOSE + JWT | 10.9.1 | Creates and checks signed tokens | Signs the JWT with HS256 and `JWT_SECRET` |
| BCrypt | in Spring Security | Changes a password into a hash that cannot be read back | Passwords are never saved as text |

### Speed and protection

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| Redis | 3.0.504 on this computer. Use a newer one online | A very fast store in memory | Short copies of shop data, sold-out marks and request limits |
| Spring Data Redis | 4.2.0 | Lets Spring use Redis | `ShopCache`, `SoldOutMarks` and `RateLimiter` |
| Lettuce | 7.8.0 | The Redis connection used by Spring | Works in the background |

### Photos

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| Thumbnailator | 0.4.21 | Makes images smaller | A small copy of each photo, at most 600 pixels, for lists |
| TwelveMonkeys WebP | 3.15.3 | Teaches Java to read WebP | Java cannot read WebP files by itself |

### API page, logs and tests

| Technology | Version | What it is | What we use it for |
|---|---|---|---|
| springdoc-openapi | 3.3.0 | Reads the controllers and describes the API | Creates `/v3/api-docs` |
| Swagger UI | 5.36.0 | A web page to see and try the API | `/swagger-ui.html`, only when `API_DOCS=true` |
| SLF4J and Logback | 2.0.20 and 1.6.6 | Write the log | The console and `logs/backend.log`, each line with its request id |
| Spring Boot Actuator | 4.2.0 | Ready-made server pages | Only `/actuator/health`, which says `UP` or `DOWN` |
| JUnit | 6.1.3 | Runs automatic tests | All files in `src/test` |
| MockMvc | in Spring Test 7.1.0 | Sends test requests without a browser | Tests of the real endpoints |
| Embedded PostgreSQL (zonky) | 2.2.3 | A temporary PostgreSQL for tests | Tests never touch your own database |

**Not used:** Lombok, Kafka, Docker, online payment and an outside login service. This shop does not need them.

## Important techniques

| Problem | How the backend solves it | Where to look |
|---|---|---|
| Two customers buy the last plant | Stock is checked and reduced in **one** SQL step. One customer succeeds, the other sees "sold out" | `changeStock` in [ProductVariantRepository](src/main/java/com/flowershop/product/repository/ProductVariantRepository.java) |
| Half of an order is saved | `@Transactional`: everything is saved together, or nothing | [CheckoutService](src/main/java/com/flowershop/checkout/service/CheckoutService.java) |
| The customer clicks twice | Each checkout has its own `checkoutKey`. The second click returns the first order | [StoreOrderService](src/main/java/com/flowershop/checkout/service/StoreOrderService.java) |
| A customer changes the price in the browser | Prices are always read from the database. If the total is different, the order stops | [CheckoutService](src/main/java/com/flowershop/checkout/service/CheckoutService.java) |
| Two people change one order at the same time | The order row is locked until the first change is finished | `findForUpdate` in [OrderRepository](src/main/java/com/flowershop/order/repository/OrderRepository.java) |
| An order skips a step | Only these moves are allowed: pending, preparing, delivering, completed. It can be cancelled before it is completed | [OrderStatus](src/main/java/com/flowershop/order/entity/OrderStatus.java) |
| Editing a price overwrites the stock | `@DynamicUpdate` saves only the changed columns | [ProductVariant](src/main/java/com/flowershop/product/entity/ProductVariant.java) |
| A stolen or old token | Each token contains a version number. A new password, or a stopped account, cancels all old tokens | [JwtConfig](src/main/java/com/flowershop/login/config/JwtConfig.java) |
| Another website uses the admin's login | The cookie is `HttpOnly` and `SameSite=Strict` | [JwtService](src/main/java/com/flowershop/login/service/JwtService.java) |
| Someone guesses passwords | At most 10 logins in 15 minutes for each visitor address. Redis counts them | [RateLimitConfig](src/main/java/com/flowershop/redis/RateLimitConfig.java) |
| Many people open the shop together | Redis keeps shop data for 60 seconds. An admin change clears it immediately | [ShopCache](src/main/java/com/flowershop/redis/ShopCache.java) |
| Redis stops | The shop continues with PostgreSQL. Only the cache and limits are off | [ShopCache](src/main/java/com/flowershop/redis/ShopCache.java) |
| A dangerous file is uploaded as a photo | The server reads the real content, not the file name, and gives it a new name | [ImageService](src/main/java/com/flowershop/image/ImageService.java) |
| Who changed this? | Spring fills in the author and dates on every save | [AuditConfig](src/main/java/com/flowershop/audit/AuditConfig.java) |
| Wrong amounts, such as 24.999999 | Money is saved as whole cents: $25.00 is `2500` | All `...Cents` fields |
| A different time zone on the server | "Today" always means today in Phnom Penh | [TimeConfig](src/main/java/com/flowershop/config/TimeConfig.java) |

## What you need

- Java 17 or newer
- PostgreSQL
- Redis (optional: without it the shop works, but the cache and request limits are off)

## First start

1. Create an empty database and its user, once, in pgAdmin or `psql`:

   ```sql
   CREATE USER flowershop WITH PASSWORD 'choose-a-password';
   CREATE DATABASE flowershopdev OWNER flowershop ENCODING 'UTF8' TEMPLATE template0;
   ```

2. Copy `.env.example` to `.env`. Every setting comes from `.env`: `application.yaml` has no values of its own, and the server does not start while a needed line is missing.

3. Create the secret key for the login tokens in PowerShell:

   ```powershell
   $bytes = New-Object byte[] 32
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
   [Convert]::ToBase64String($bytes)
   ```

4. Fill in `.env`:

   | Setting | Value |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://localhost:5432/flowershopdev` |
   | `DB_USER`, `DB_PASSWORD` | The database user from step 1 |
   | `JWT_SECRET` | The key from step 3 |
   | `ADMIN_EMAIL` | The email of the admin |
   | `ADMIN_PASSWORD` | 12 characters or more. Use letters, numbers, `-` and `_` |
   | `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | Your Redis. The password can be empty |
   | `SERVER_PORT` | `8080` |
   | `JWT_SECURE_COOKIE` | `false` on your computer, `true` on a server with HTTPS |
   | `UPLOAD_DIR` | `uploads`, the folder for the photos |
   | `LOG_FILE` | `logs/backend.log` |
   | `ALERT_WEBHOOK_URL` | Empty, or a chat webhook, see [Logs, health check and alerts](#logs-health-check-and-alerts) |
   | `ALERT_MINUTES_BETWEEN` | `10` |
   | `API_DOCS` | `true` shows Swagger. Use `false` on a public server |

5. Start the server inside the `backend` folder:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   You can also run `BackendApplication` in IntelliJ. Open the `backend` folder as the project, so the server finds `.env`.

The server creates the tables and the admin account. Check it at http://localhost:8080/api/store/shop.
Then delete the `ADMIN_PASSWORD` line from `.env`, because the account is already saved.

## Swagger: see and try all endpoints

1. Set `API_DOCS=true` in `.env` and restart the server.
2. Open http://localhost:8080/swagger-ui.html.
3. Run `POST /api/admin/login` and copy the `token` from the answer.
4. Choose **Authorize**, paste the token without the word Bearer, and confirm.

Swagger uses your real database, so everything you send is really saved.

## Login

`POST /api/admin/login` answers with a token that works for 8 hours:

```json
{ "token": "eyJ...", "tokenType": "Bearer", "expiresInSeconds": 28800, "role": "ADMIN" }
```

Postman and other apps send it with every admin request:

```
Authorization: Bearer eyJ...
```

The same token is also set in a safe cookie (`admin_token`) for the website.

## Roles

| Work | ADMIN | STAFF |
|---|---|---|
| See orders, move them forward, receive cash, cancel | Yes | Yes |
| Change stock and see its history | Yes | Yes |
| See products, categories and customers | Yes | Yes |
| Change own name, email, password and photo | Yes | Yes |
| Refund or reopen an order | Yes | No |
| Add, change or delete products and categories | Yes | No |
| Dashboard, shop settings and delivery times | Yes | No |
| Staff accounts | Yes | No |

There is exactly one `ADMIN`. The admin adds staff with `POST /api/admin/staff`, and stops an account by setting
`active` to `false`.

## Author and dates

The server records who created and last changed the data, and when. Admin answers show it in `audit`:

```json
"audit": {
  "createdAt": "2026-12-17T03:10:00Z", "createdBy": "Dara",
  "updatedAt": "2026-12-17T04:25:00Z", "updatedBy": "Sok"
}
```

- An empty author means a customer (a new order) or the system (the first admin).
- The order history and the stock history also show who made each change.
- Times are in UTC. Phnom Penh is 7 hours later.
- Customers never see these names.

## Error messages

Every error has an English `code` for the website and a Khmer `detail` to show to people:

```json
{ "status": 409, "title": "Conflict", "detail": "មានទំនិញមួយអស់ស្តុកហើយ", "code": "OUT_OF_STOCK" }
```

| Status | Meaning |
|---|---|
| 400 | Something in the request is wrong. `fields` lists the wrong fields |
| 401 | Not logged in, or the token has ended |
| 403 | The role cannot do this |
| 404 | Not found |
| 409 | A shop rule refused it, such as sold out |
| 413 | The image is larger than 5 MB |
| 429 | Too many attempts |
| 500 | An error in the server. `detail` ends with `(លេខកូដ 3f9a0c51b2e7)`, the request id. Search the log for it |

## Logs, health check and alerts

**Log file.** The log goes to the console and to `LOG_FILE`. A new file starts every day or at 10 MB. Files older than 30 days are deleted, and all files together stay under 1 GB. On a server, let only the shop user read the log folder.

**Request id.** Every request gets a random id of 12 letters, such as `3f9a0c51b2e7`. It is on each log line of that request, in the `X-Request-Id` answer header, and at the end of a server error message. When staff report an error, ask for this code and search the log:

```powershell
Select-String -Path logs\backend.log -Pattern 3f9a0c51b2e7
```

An id sent by a visitor is never used, so nobody can write fake lines into the log. Server errors log the method and the address, never the request body, passwords or tokens.

**Health check.** `GET /actuator/health` answers `{"status":"UP"}` (200), or `{"status":"DOWN"}` (503) when PostgreSQL cannot be reached. It shows no details. Redis does not count, because the shop works without it. Every other `/actuator` page is closed.

**Alerts.** Put a Slack, Discord or Google Chat webhook address in `ALERT_WEBHOOK_URL` to get a message for each `ERROR` in the log. It must start with `https://`, or the server does not start. The message has only the time, the class, the error type and the request id: never the error text or customer data. At most one message comes in `ALERT_MINUTES_BETWEEN` minutes, and the next one says how many errors came in between. The webhook address is a password: keep it only in `.env`.

The website does the same for its own errors: see `frontend/src/instrumentation.ts`.

## Tests

```powershell
.\mvnw.cmd test
```

The tests start their own temporary PostgreSQL, so your database is not touched.
They read `src/test/resources/test.env.properties` in place of `.env`, so they never use your keys or your alert address. Their log goes to `target/test-logs`.
To include the Redis tests, first run `$env:TEST_REDIS_PORT = "6379"`. They use Redis database 15.

## Folders

Each controller has its own folder in `src/main/java/com/flowershop`:

| Folder | Controller | Content |
|---|---|---|
| `login` | [AdminLoginController](src/main/java/com/flowershop/login/controller/AdminLoginController.java) | Log in, log out and the token |
| `me` | [AdminMeController](src/main/java/com/flowershop/me/controller/AdminMeController.java) | My own profile, password and photo |
| `staff` | [AdminStaffController](src/main/java/com/flowershop/staff/controller/AdminStaffController.java) | Accounts, roles and staff |
| `category` | [AdminCategoryController](src/main/java/com/flowershop/category/controller/AdminCategoryController.java) | Categories |
| `product` | [AdminProductController](src/main/java/com/flowershop/product/controller/AdminProductController.java) | Products, sizes and photos |
| `stock` | [AdminStockController](src/main/java/com/flowershop/stock/controller/AdminStockController.java) | Stock and its history |
| `order` | [AdminOrderController](src/main/java/com/flowershop/order/controller/AdminOrderController.java) | Order status, cash and refunds |
| `customer` | [AdminCustomerController](src/main/java/com/flowershop/customer/controller/AdminCustomerController.java) | Customers and phone numbers |
| `dashboard` | [AdminDashboardController](src/main/java/com/flowershop/dashboard/controller/AdminDashboardController.java) | Numbers for the first admin page |
| `settings` | [AdminSettingsController](src/main/java/com/flowershop/settings/controller/AdminSettingsController.java) | Shop settings and delivery times |
| `shop` | [StoreShopController](src/main/java/com/flowershop/shop/controller/StoreShopController.java) | Shop information for customers |
| `catalog` | [StoreCatalogController](src/main/java/com/flowershop/catalog/controller/StoreCatalogController.java) | Categories and products for customers |
| `checkout` | [StoreOrderController](src/main/java/com/flowershop/checkout/controller/StoreOrderController.java) | Cart check, checkout and tracking |

Inside each one:

| Folder | Job |
|---|---|
| `controller` | Receives the request |
| `service` | Applies the shop rules |
| `repository` | Talks to PostgreSQL |
| `entity` | One class for each table, and its fixed values such as `OrderStatus` |
| `dto` | The data that comes in and goes out |

A folder contains only the parts it needs. `login` also has `config`, for the token and the first admin. If two controllers use one file, it stays with the controller that mainly owns it. For example, `catalog` and `shop` have no table of their own, so they use `product`, `category` and `settings`.

These folders are shared by all features:

| Folder | Content |
|---|---|
| `audit` | Author and dates of every change |
| `image` | Checks and saves photos in `uploads/` |
| `redis` | Cache, sold-out marks and request limits |
| `common`, `config` | Errors, pages, time, security and Swagger |

## Database files

They are in `src/main/resources/db/migration`, and run automatically at the next start:

| File | Content |
|---|---|
| `V1__create_tables.sql` | The first 12 tables |
| `V2__add_roles.sql` | The `roles` table and staff accounts |
| `V3__add_authors_and_dates.sql` | Author and dates |
| `V4__add_product_shop.sql` | Shop name and phone of each product |
| `V5__add_order_item_shop.sql` | Shop name of each order line |

Never edit a file that has already run. Add a new one, such as `V6__add_something.sql`.

## Add a new endpoint

1. Write the rule in the service, and keep the controller short.
2. Add `@Operation(summary = "...")`. A new controller also needs `@Tag(name = "...")`.
3. An admin endpoint is only for `ADMIN`, until you allow `STAFF` in `config/SecurityConfig.java`.
4. For a table that can change, let the entity extend `Audited`, and add the four author and date columns.
5. Add a test.

## Common problems

| Problem | Solution |
|---|---|
| `Could not resolve placeholder X` | The line `X=` is missing in `.env`. Copy it from `.env.example` |
| `Set JWT_SECRET in .env` or `JWT_SECRET is the public example key` | Make a new key, see step 3 of First start |
| `Set ADMIN_EMAIL and ADMIN_PASSWORD...` | Fill in both in `.env`. The password needs 12 characters or more |
| `Port 8080 was already in use` | The server is already running. Stop the other one first |
| `password authentication failed` | Check `DB_USER` and `DB_PASSWORD` in `.env` |
| Red imports in IntelliJ, but the build works | Open the Maven panel and choose **Reload All Maven Projects** |
| Forgotten admin password | Add `ADMIN_RESET_PASSWORD=a-new-password` to `.env`, restart, then delete the line. All old logins stop |

## Before going online

- Make a new `JWT_SECRET` and a strong `DB_PASSWORD`. The old example key is public: the server refuses it when `JWT_SECURE_COOKIE=true`.
- Set `JWT_SECURE_COOKIE=true` and `API_DOCS=false`.
- Set `LOG_FILE` to a folder that only the shop user can read, such as `/var/log/flowershop/backend.log`.
- Set `ALERT_WEBHOOK_URL`, and let the server check `/actuator/health` every minute.
- Let only Next.js reach port 8080.
- Back up the database and `uploads/` together.
- Never put passwords in Git: not in `.env`, `.env.example` or `application.yaml`.
