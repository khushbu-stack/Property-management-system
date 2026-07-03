# AI Usage Disclosure

Per project spec section 7, this document states which AI tool was
used, for what, and how — including key prompts that produced
significant parts of the system.

## Tool used

Claude (Anthropic), via the Claude.ai chat interface with code
execution.

## What it was used for

- Reviewing the original relational schema (provided by the team)
  against the project's required queries, identifying gaps (no price
  column on `Property`, decimal-typed phone numbers, no listing-type
  distinction between sale and rental properties), and writing a
  documented migration (`sql/02_migration.sql`) that fixes them
  without altering the original schema or data.
- Writing and verifying all 6 required SQL queries (a)–(f) against a
  real MySQL 8 instance loaded with the team's actual data.
- Writing the Spring Boot backend: REST controllers, DAO classes using
  plain JDBC (`JdbcTemplate`, no ORM/Hibernate), and model/DTO classes.
- Writing the React frontend (single HTML file, no build step):
  property listings with filters, the admin query console, the office
  reporting dashboard, and the agent portal with sign-in and a
  record-deal form.
- Testing: the SQL was executed directly against MySQL; the frontend
  was rendered and clicked through in a headless Chrome browser
  (Puppeteer) end-to-end, including filling in and submitting the
  "record a deal" form and confirming the resulting database writes,
  to catch real bugs before delivery (e.g. an overly strict SQL
  console keyword filter that rejected a normal trailing semicolon,
  and a rent-price formula that produced unrealistic values for
  newly-generated demo data — both were found and fixed this way).

## How it was used — representative prompts

> "see this make full working website i have database mean i create
> table already in mysql"

> "apply any thing that my my project attractive to recruiter and
> impressive"

> [pasted the team's actual `CREATE TABLE` / `INSERT` SQL]

> "if u dont like my table u can create other" — followed by a
> clarifying exchange about three specific schema decisions (adding a
> price column to `Property`, fixing the phone number column types,
> and how to interpret "time on market" for query (e)), each answered
> explicitly before any code was written.

> "do this" / "Continue" — directing the build to proceed through SQL
> verification, backend implementation, and frontend implementation in
> sequence.

## What the team should be able to explain at the viva

Per spec section 7(2), the team owns this output and should be able to
answer questions on any part of it. In particular, be ready to explain:

- Why `Property.price` and `Property.listing_type` were added, and
  what `time_on_market = end_date − listing_date` assumes.
- Why the DAO layer uses `JdbcTemplate` with hand-written SQL instead
  of an ORM, and where each required query (a)–(f) lives in the code
  (`PropertyDao` and `TransactionDao`).
- How the SQL console in the Admin tab is restricted to `SELECT`
  statements, and why that matters.
- How the Agent Portal's "record a deal" flow keeps `Property.status`,
  `Transactions`, and `Client` consistent with a single form
  submission.
