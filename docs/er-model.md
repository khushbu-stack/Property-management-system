# E-R Model — Real Estate Office DBMS

## Entities and attributes

**Agent**
underlined primary key: `agent_id`
other attributes: `name`, `phone_no`

**Client**
underlined primary key: `client_id`
other attributes: `client_name`, `contact`

**Property**
underlined primary key: `property_id`
other attributes: `address`, `locality`, `city`, `year_build`,
`listing_date`, `status` (Available / Sold / Rented), `bedrooms`,
`size`, `owner_name`, `price`, `listing_type` (sale / rent)

**Transaction** (weak-ish entity representing a closed deal)
underlined primary key: `id`
other attributes: `end_date`, `monthly_rent`, `sale_price`

## Relationships

- **Agent — Property** ("represents"), 1-to-many. One agent is
  assigned to many properties; each property has exactly one
  responsible agent (`Property.agent_id` is a foreign key into
  `Agent`). Cardinality: Agent (1) — (0..N) Property.

- **Agent — Transaction** ("facilitates"), 1-to-many. Each closed
  deal is facilitated by exactly one agent; an agent facilitates many
  deals over time. Cardinality: Agent (1) — (0..N) Transaction.

- **Client — Transaction** ("party to"), 1-to-many. Each transaction
  has exactly one client (the buyer or tenant); a client may appear
  in multiple transactions over time. Cardinality: Client (1) — (0..N)
  Transaction.

- **Property — Transaction** ("is the subject of"), 1-to-many in this
  schema: each transaction concerns exactly one property, and (in the
  sample data and the schema as built) a property has at most one
  transaction recorded against it at a time. In a system tracking
  full rental history this would be many-to-many over time (a
  property can be rented, vacated, and rented again), but the current
  schema models only the most recent/relevant deal per property,
  consistent with the sample data provided.

## Assumptions (stated per spec instruction 2)

1. A property is for sale **or** for rent, not both at once — this is
   the `listing_type` attribute added during relational refinement
   (see migration changelog). The end-user description doesn't state
   this explicitly, but real listings sites (referenced in the spec's
   "Data Generation" section, e.g. magicbricks.com) consistently model
   it this way.
2. `Property.price` represents the asking sale price when
   `listing_type = 'sale'`, or the monthly rent when
   `listing_type = 'rent'`. This is a deliberate denormalization
   (rather than two separate nullable columns) chosen to keep query
   (b)/(c)'s price filters simple; it is documented in code comments
   wherever it's used.
3. "Time on market" (required by query (e)) is interpreted as the
   number of days between `Property.listing_date` and the closing
   `Transaction.end_date`, since the schema does not separately track
   a transaction "start" date.
4. Each `Transaction` row represents either a sale (`sale_price > 0`,
   `monthly_rent = 0`) or a rental (`monthly_rent > 0`,
   `sale_price = 0`), never both — this matches how the original
   `Transactions` table was populated.
5. City is effectively constant across the sample data (Hyderabad);
   the schema still carries `city` on `Property` to support multiple
   cities in a larger deployment, per the spec's instruction to
   demonstrate queries "in your city."

## Primary keys, summarized

| Entity | Primary key | Notes |
|---|---|---|
| Agent | `agent_id` (int) | |
| Client | `client_id` (varchar) | e.g. `C1001` |
| Property | `property_id` (int) | |
| Transaction | `id` (varchar) | e.g. `T101` |

## Foreign keys, summarized

| Table | Column | References |
|---|---|---|
| Property | `agent_id` | Agent(`agent_id`) |
| Transaction | `client_id` | Client(`client_id`) |
| Transaction | `property_id` | Property(`property_id`) |
| Transaction | `agent_id` | Agent(`agent_id`) |

*(A hand-drawn or tool-generated box-and-line diagram following this
table should accompany Deliverable 1 — this document supplies the
entities, attributes, cardinalities, and assumptions text the spec
explicitly asks for, and is intentionally kept to the rubric's
two-page limit. The relational design that follows directly from this
model is in `sql/01_original_schema.sql` and `sql/02_migration.sql`.)*
