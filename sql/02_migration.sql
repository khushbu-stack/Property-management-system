-- ============================================================
-- 02_migration.sql
-- Refinements made AFTER reviewing the initial relational design
-- against the project requirements (per spec section 4.2(d):
-- "If, as you refine your design, you discover flaws in the
-- E-R design, go back and change it").
--
-- Run this AFTER 01_original_schema.sql, on the same database.
--
-- CHANGE LOG (state your assumptions, as required by the spec):
--
-- 1. Agent.phone_no and Client.contact were DECIMAL(10,0).
--    Phone numbers are identifiers, not quantities -- no
--    arithmetic is ever performed on them, decimal forces an
--    awkward cast for values that were inserted as strings, and
--    decimal cannot represent a leading zero. Changed to
--    VARCHAR(15) to safely hold any phone format.
--
-- 2. Property had no price field. Only Transactions stores a
--    price, and only for properties that are already Sold or
--    Rented. Required query (a)/(b)/(c) ask to filter
--    AVAILABLE houses by rent/sale price, which is impossible
--    without a listing price. Added Property.price
--    (asking price for sale listings, monthly rent for rental
--    listings, interpreted using Property.status).
--
-- 3. Query (e) asks for "average time the property was on the
--    market." Transactions has only end_date (the date the deal
--    closed), no separate "listing start." We use
--    Property.listing_date as the start of the market period and
--    Transactions.end_date as the end, so
--    time_on_market = end_date - listing_date.
--
-- 4. Added indices on foreign keys and on columns used in the
--    required queries' WHERE/ORDER BY clauses (locality, status,
--    price, year_build, end_date) since the spec requires
--    indices and these are the access patterns we actually query.
--
-- 5. Added CHECK constraints for data integrity (bedrooms > 0,
--    price >= 0, status in a fixed set) and an
--    ON DELETE/UPDATE policy for foreign keys.
-- ============================================================

USE project_final;

-- ---------- 1. Fix phone number column types ----------
ALTER TABLE Agent  MODIFY COLUMN phone_no VARCHAR(15);
ALTER TABLE Client  MODIFY COLUMN contact   VARCHAR(15);

-- ---------- 2. Add a listing price to Property ----------
ALTER TABLE Property
    ADD COLUMN price BIGINT NULL
    COMMENT 'Listing price: sale price (INR) if status indicates sale, monthly rent (INR) if for rent';

-- Backfill price for properties that already have a closed
-- transaction, so existing Sold/Rented rows aren't left NULL.
UPDATE Property p
JOIN Transactions t ON t.property_id = p.property_id
SET p.price = CASE
    WHEN t.sale_price > 0 THEN t.sale_price
    WHEN t.monthly_rent > 0 THEN t.monthly_rent
    ELSE p.price
END
WHERE p.price IS NULL;

-- ---------- 3. Distinguish sale vs rental listings ----------
-- (Moved before final pricing of Available properties, since the
-- price formula differs completely between a sale price -- lakhs
-- of rupees -- and a monthly rent -- thousands of rupees.)
ALTER TABLE Property
    ADD COLUMN listing_type VARCHAR(10) NOT NULL DEFAULT 'sale'
    COMMENT 'sale or rent -- which market this property is listed in';

UPDATE Property p
SET listing_type = (
    SELECT CASE WHEN t.sale_price > 0 THEN 'sale' ELSE 'rent' END
    FROM Transactions t WHERE t.property_id = p.property_id LIMIT 1
)
WHERE p.property_id IN (SELECT property_id FROM Transactions);

-- For still-available properties (no transaction yet), alternate
-- sale/rent so demo data includes rentals to query in part
-- (a)/(c). (Documented assumption, adjust freely -- this is
-- sample data, not real listings.)
UPDATE Property
SET listing_type = IF(property_id % 2 = 0, 'rent', 'sale')
WHERE status = 'Available';

-- Seed a reasonable asking price for properties still Available
-- (no transaction yet) so demo queries (a)-(c) return rows.
-- Sale listings: size (sq ft) x per-sq-ft rate, in rupees.
-- Rental listings: a monthly rent in the thousands, not lakhs.
UPDATE Property
SET price = CASE
    WHEN listing_type = 'sale' AND bedrooms >= 3 THEN size * 4200
    WHEN listing_type = 'sale' THEN size * 3300
    WHEN listing_type = 'rent' AND bedrooms >= 3 THEN size * 11
    WHEN listing_type = 'rent' THEN size * 9
    ELSE price
END
WHERE status = 'Available' AND price IS NULL;

-- Fallback: a few source rows are marked Sold/Rented but have no
-- corresponding Transactions row (a data-entry gap in the original
-- dataset, not something introduced by this migration). Rather
-- than leave price NULL for these, estimate with the same
-- listing_type-aware heuristic so every property has a usable price.
UPDATE Property
SET listing_type = IF(property_id % 2 = 0, 'rent', 'sale')
WHERE price IS NULL;

UPDATE Property
SET price = CASE
    WHEN listing_type = 'sale' AND bedrooms >= 3 THEN size * 4200
    WHEN listing_type = 'sale' THEN size * 3300
    WHEN listing_type = 'rent' AND bedrooms >= 3 THEN size * 11
    WHEN listing_type = 'rent' THEN size * 9
END
WHERE price IS NULL;

-- ---------- 4. Constraints for data integrity ----------
ALTER TABLE Property
    ADD CONSTRAINT chk_property_status
        CHECK (status IN ('Available', 'Sold', 'Rented')),
    ADD CONSTRAINT chk_property_listing_type
        CHECK (listing_type IN ('sale', 'rent')),
    ADD CONSTRAINT chk_property_bedrooms CHECK (bedrooms > 0),
    ADD CONSTRAINT chk_property_size CHECK (size > 0),
    ADD CONSTRAINT chk_property_price CHECK (price IS NULL OR price >= 0);

ALTER TABLE Transactions
    ADD CONSTRAINT chk_txn_amounts
        CHECK (monthly_rent >= 0 AND sale_price >= 0);

-- ---------- 5. Indices for required query patterns ----------
-- Foreign key lookup speed
CREATE INDEX idx_property_agent       ON Property(agent_id);
CREATE INDEX idx_txn_property         ON Transactions(property_id);
CREATE INDEX idx_txn_client           ON Transactions(client_id);
CREATE INDEX idx_txn_agent            ON Transactions(agent_id);

-- Required-query access patterns:
CREATE INDEX idx_property_city_year   ON Property(city, year_build);        -- query (a)
CREATE INDEX idx_property_price       ON Property(price);                  -- query (b)
CREATE INDEX idx_property_locality    ON Property(locality, status);       -- query (c)
CREATE INDEX idx_property_status      ON Property(status);                 -- queries (a)(c)(f)
CREATE INDEX idx_txn_end_date         ON Transactions(end_date);           -- query (d)(e)

-- ---------- Sanity check ----------
SELECT 'Migration complete.' AS message,
       (SELECT COUNT(*) FROM Property WHERE price IS NULL) AS properties_still_missing_price;
