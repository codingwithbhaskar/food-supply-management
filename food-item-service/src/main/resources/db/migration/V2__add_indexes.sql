-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findByCategory
CREATE INDEX idx_food_items_category ON food_items (category);

-- existsByNameIgnoreCase and existsByNameIgnoreCaseAndIdNot compare
-- LOWER(name). uk_food_items_name indexes name exactly and cannot serve a
-- case-insensitive match, so the duplicate check needs its own index.
CREATE INDEX idx_food_items_name_lower ON food_items (LOWER(name));

-- No index on is_active. findByIsActiveTrue matches most rows, and Postgres
-- correctly prefers a scan over an index for a predicate that selective.
