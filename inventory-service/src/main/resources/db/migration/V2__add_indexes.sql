-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findByFoodItemId, and getTotalAvailableQuantityForFoodItem which adds
-- status = 'AVAILABLE'. One composite index serves both.
CREATE INDEX idx_inventory_food_item_status ON inventory (food_item_id, status);

-- findByStatus
CREATE INDEX idx_inventory_status ON inventory (status);

-- findByExpiryDateBefore and findByExpiryDateBetween
CREATE INDEX idx_inventory_expiry_date ON inventory (expiry_date);

-- findLowStockItems compares two columns to each other
-- (quantity < min_stock_level). No plain index can serve that, so it is
-- left as a scan rather than adding one that would never be used.
