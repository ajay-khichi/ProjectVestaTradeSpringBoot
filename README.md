# VestaTrade — Stock Trading & Portfolio Management Platform

VestaTrade is a full-stack **Spring Boot + JSP + MySQL** equity trading and portfolio management web application supporting role-based Trader and Admin workflows, interactive stock price charts, KYC account verification, wallet deposits/withdrawals, and asynchronous email notifications.

---

## Key Features

- **Interactive Stock Charts & Trading (`trading.jsp`)**: Real-time Chart.js price history graphs for every stock, Buy/Sell order ticket, live order total calculator, available wallet balance, and current holdings check.
- **Portfolio & P&L Tracking (`portfolio.jsp`)**: Automatic weighted average buy price, current market value, and unrealized gain/loss (`₹` and `%`) across all holdings.
- **Wallet & Payments (`wallet.jsp`)**: Integrated Razorpay test checkout (configured via `.env`) with automatic fallback to instant sandbox demo deposits, plus withdrawal validation and transaction logs.
- **Admin Console (`adminhome.jsp`, `verifypage.jsp`)**: Live stock price updates (automatically recorded into `stock_price_history` for charts), stock CRUD, customer management, and KYC verification queue (`PENDING`, `VERIFIED`, `REJECTED`, `SUSPENDED`).
- **Async Email Notifications (`EmailService`)**: Non-blocking, fault-tolerant HTML email alerts (registration, login alert, KYC status updates, deposits, withdrawals, buy/sell confirmations) configured securely via `.env`.
- **Clean Error Handling & Auth Guard**: Custom `error.jsp` + `GlobalExceptionHandler` + `CustomErrorController` (no Spring Boot Whitelabel Error Pages) and a lightweight `AuthInterceptor` enforcing session & role access control.

---

## Tech Stack

- **Backend**: Java 21, Spring Boot 4.0.6 (Web MVC, Data JPA, Mail, Async)
- **Views & Frontend**: JSP, JSTL, Bootstrap 5.3, Bootstrap Icons, Chart.js 4
- **Database**: MySQL 8+ (JPA/Hibernate)
- **Payments**: Razorpay Java SDK
- **Build & Deploy**: Maven (`vestatrade.war`), Docker (multi-stage JDK 21), Render + TiDB Cloud Serverless

---

## Demo Credentials (Sandbox / Portfolio Evaluation)

When `DEMO_SEED_ENABLED=true` (enabled by default in local/demo environments), `DataSeeder` automatically seeds sample NSE stocks, price history, and two **non-production demo accounts** on startup:

| Role | Email | Password | Notes |
| :--- | :--- | :--- | :--- |
| **Test Trader** | `trader@vestatrade.demo` | `Trader@123` | Pre-verified KYC & pre-loaded with `₹1,00,000.00` demo wallet balance |
| **Test Admin** | `admin@vestatrade.demo` | `Admin@123` | Full access to stock price updates, stock CRUD, and KYC verification queue |

> **Security Note**: These credentials are strictly for local/sandbox evaluation. For any real production deployment, set `DEMO_SEED_ENABLED=false` in your `.env` or environment variables.

---

## Project Structure

```text
src/main/java/com/ignishers/
├── config/          # AuthInterceptor, WebMvcConfig, DataSeeder
├── controller/      # Login, Customer, Admin, Stock, Order & Payment controllers
├── dao/ & daoimpl/  # Data access layer
├── enums/           # Role, AccountStatus, OrderType, OrderStatus, FundType, etc.
├── exception/       # GlobalExceptionHandler & CustomErrorController
├── pojo/            # JPA entities (User, Customer, Admin, Stock, StockPriceHistory, Order, Wallet, etc.)
├── repository/      # Spring Data repositories
└── service/         # Async .env-configured EmailService

src/main/webapp/WEB-INF/views/   # JSP views (dashboards, trading chart, portfolio, wallet, error.jsp)
src/main/resources/              # application.properties, static CSS & JS
```

---

## Local Setup & Configuration

### 1. Prerequisites
- JDK 21+
- Maven 3.9+
- MySQL 8+ running locally with a database named `cdgi26` (or update `src/main/resources/application-dev.properties`).

### 2. Configure `.env`
Copy `.env.example` to `.env` in the project root and fill in your credentials (`.env` is gitignored and must never be committed):

```env
MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
SENDER_EMAIL=your-email@gmail.com
GMAIL_APP_PASSWORD=xxxx xxxx xxxx xxxx
MAIL_CC=

RAZORPAY_KEY_ID=rzp_test_your_key_id
RAZORPAY_SECRET=your_razorpay_secret

DEMO_SEED_ENABLED=true
```

> If `SENDER_EMAIL` / `GMAIL_APP_PASSWORD` are left blank, the application still runs smoothly and logs a warning instead of failing requests.

### 3. Run Locally
```bash
mvn spring-boot:run
```
Open `http://localhost:8888` in your browser.

### 4. Build Production WAR
```bash
mvn clean package -DskipTests
```
The deployable artifact is generated at `target/vestatrade.war`.

---

## Deploying Free on Render + TiDB Cloud + cron-job.org

1. **Create Free TiDB Serverless Database** ([tidbcloud.com](https://tidbcloud.com)):
   - Create a Serverless cluster, create database `vestatrade` (or use `test`), and copy the host, username, and password.
   - Build your JDBC URL:
     ```text
     jdbc:mysql://<tidb-host>:4000/vestatrade?sslMode=VERIFY_IDENTITY&useUnicode=true&characterEncoding=UTF-8
     ```
2. **Deploy Docker Container on Render** ([render.com](https://render.com)):
   - Click **New -> Blueprint** (uses `render.yaml`) or **New -> Web Service** -> select this GitHub repo -> **Docker** runtime -> **Free** plan.
   - Add environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SENDER_EMAIL`, `GMAIL_APP_PASSWORD`, `RAZORPAY_KEY_ID`, `RAZORPAY_SECRET`.
3. **Prevent Free-Tier Cold Starts with cron-job.org** ([cron-job.org](https://cron-job.org)):
   - Create a free Cronjob -> URL: `https://<your-render-app>.onrender.com/` -> Method: `GET` -> Schedule: **Every 10 minutes**.
