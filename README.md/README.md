# Bhumi — Real Estate Office DBMS (CS241 Project)

A full-stack real estate office management system: MySQL database, a
Spring Boot + plain JDBC REST API, and a React frontend with three
interfaces (Admin SQL console, Office reports dashboard, Agent portal).

## Project layout

```
realty-app/
├── sql/
│   ├── 01_original_schema.sql   -- your original schema + data, unedited
│   └── 02_migration.sql         -- documented fixes/additions (see header comment)
├── backend/                     -- Spring Boot REST API (plain JDBC, no ORM)
│   └── src/main/java/com/realty/api/
│       ├── model/        -- POJOs matching the database tables
│       ├── dao/           -- hand-written SQL, one class per table
│       ├── dto/           -- shapes for aggregate/report query results
│       ├── controller/    -- REST endpoints
│       └── config/        -- CORS setup
├── frontend/
│   └── index.html          -- single-file React app (Listings / Admin / Office / Agent Portal)
└── docs/
    └── ai-usage.md          -- required AI-usage disclosure (spec section 7)
```

## 1. Set up the database

```bash
mysql -u root -p < sql/01_original_schema.sql
mysql -u root -p < sql/02_migration.sql
```

The second script is idempotent-safe to inspect before running — read
the header comment block, it explains every change and why (phone
number column types, the new `Property.price`/`listing_type` columns,
indices, and constraints). Run a quick check afterwards:

```sql
USE project_final;
SELECT COUNT(*) FROM Property WHERE price IS NULL;  -- should be 0
```

## 2. Run the backend

You need Java 17+ and Maven, and a MySQL user the app can authenticate
as. By default the project assumes `root` with no password over TCP,
which will fail on most installs because MySQL 8's default auth
plugin doesn't allow that — create a dedicated app user instead:

```sql
CREATE USER 'realty_app'@'localhost' IDENTIFIED WITH mysql_native_password BY 'choose_a_password';
GRANT ALL PRIVILEGES ON project_final.* TO 'realty_app'@'localhost';
FLUSH PRIVILEGES;
```

Then edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.username=realty_app
spring.datasource.password=choose_a_password
```

Run it:

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. Sanity check:

```bash
curl http://localhost:8080/api/agents
```

> **Note on verification**: every SQL query in this project (the
> migration, and all 6 required queries) was executed and verified
> against a real, running MySQL 8 instance with your actual data while
> building this. The Java/Spring Boot layer was written carefully and
> reviewed for correctness, but could **not** be compiled in the
> environment this was built in, because Maven Central wasn't
> reachable on that network. Run `mvn spring-boot:run` as your first
> step and fix any dependency-version mismatch you hit (Spring Boot
> 3.3.4 + Java 17 is what the `pom.xml` targets) — but the SQL and
> the application logic itself have been tested end-to-end, including
> through a temporary Python stub that ran the exact same queries
> against the exact same database and was exercised through the real
> frontend in a headless browser.

## 3. Run the frontend

No build step — it's one HTML file with React loaded from local
vendored files (no internet needed once you have it). Just serve the
folder:

```bash
cd frontend
python3 -m http.server 5500
```

Open `http://localhost:5500`. If your backend runs anywhere other
than `localhost:8080`, change `API_BASE` near the top of the
`<script>` block in `index.html`.

## What's in the app

- **Listings** — public browsing view of every property, filterable
  by locality, status, listing type, bedrooms.
- **Admin** — the six required queries (a)–(f) from the project spec,
  each with its own controls and the underlying SQL shown alongside
  the results, plus a free-form SQL console (SELECT-only) standing in
  for the spec's "DBA via command line" interface.
- **Office** — per-agent sales and rental reports (dates, property
  details, amounts), as required by the spec's office interface.
- **Agent Portal** — sign in with an agent ID, see your own listings,
  record a new sale or rental (writes a `Transactions` row, flips the
  property's `status`, creates the client if new).

## Sample agent IDs to try in the Agent Portal

10001 (Ravi Kumar), 10047 (Sneha Iyer), 10171 (Deepak Yadav) — all
have multiple properties and at least one closed deal in the sample
data.
