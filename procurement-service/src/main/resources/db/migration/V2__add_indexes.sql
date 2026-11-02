-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findOverdueOrders (status = 'ORDERED' AND expected_delivery_date < today),
-- plus findByStatus and countByStatus from the leading column.
CREATE INDEX idx_procurements_status_expected_delivery ON procurements (status, expected_delivery_date);

-- findByFoodItemId
CREATE INDEX idx_procurements_food_item_id ON procurements (food_item_id);

-- findByOrderDateBetween
CREATE INDEX idx_procurements_order_date ON procurements (order_date);

-- findBySupplierNameIgnoreCase
CREATE INDEX idx_procurements_supplier_name_lower ON procurements (LOWER(supplier_name));

-- getDeliveredProcurementCost and getCommittedProcurementCost aggregate over
-- most of the table, so the status index above is all they can use.
