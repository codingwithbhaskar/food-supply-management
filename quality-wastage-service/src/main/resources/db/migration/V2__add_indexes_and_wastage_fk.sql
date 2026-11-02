-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findByInventoryId
CREATE INDEX idx_quality_inspections_inventory_id ON quality_inspections (inventory_id);

-- findByFoodItemId
CREATE INDEX idx_quality_inspections_food_item_id ON quality_inspections (food_item_id);

-- findByInspectionDateBetween
CREATE INDEX idx_quality_inspections_inspection_date ON quality_inspections (inspection_date);

-- findByResult and countByResult from the leading column, and
-- findFailedInspectionsPendingWastage (result <> 'PASSED' AND NOT wastage_recorded).
CREATE INDEX idx_quality_inspections_result_wastage ON quality_inspections (result, wastage_recorded);

-- findByInspectionId and existsByInspectionId, both on the create path
CREATE INDEX idx_wastage_records_inspection_id ON wastage_records (inspection_id);

CREATE INDEX idx_wastage_records_inventory_id ON wastage_records (inventory_id);
CREATE INDEX idx_wastage_records_food_item_id ON wastage_records (food_item_id);
CREATE INDEX idx_wastage_records_reason ON wastage_records (reason);
CREATE INDEX idx_wastage_records_wastage_date ON wastage_records (wastage_date);

-- Both tables are owned by this service, so this reference can be enforced.
-- A wastage record without its inspection has no meaning: the inspection is
-- what justifies the write-off and caps the quantity.
--
-- Not ON DELETE CASCADE, for the same reason as above: deleting an inspection
-- that has a wastage record now returns 409 instead of orphaning the record.
-- inventory_id and food_item_id stay unconstrained -- they belong to other
-- services' databases and no foreign key can reach them.
ALTER TABLE wastage_records
    ADD CONSTRAINT fk_wastage_records_inspection
    FOREIGN KEY (inspection_id) REFERENCES quality_inspections (id);
