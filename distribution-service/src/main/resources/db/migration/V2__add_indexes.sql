-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findByBeneficiaryId, findByBeneficiaryIdAndStatus, and
-- getTotalDeliveredQuantityForBeneficiary (beneficiary_id + DELIVERED).
CREATE INDEX idx_distributions_beneficiary_status ON distributions (beneficiary_id, status);

-- findByFoodItemId and getTotalDeliveredQuantityForFoodItem
CREATE INDEX idx_distributions_food_item_status ON distributions (food_item_id, status);

-- findByStatus and countByStatus, which filter on status alone
CREATE INDEX idx_distributions_status ON distributions (status);

-- findByDistributionDateBetween
CREATE INDEX idx_distributions_distribution_date ON distributions (distribution_date);

-- findByDistributionCentreIgnoreCase
CREATE INDEX idx_distributions_centre_lower ON distributions (LOWER(distribution_centre));
