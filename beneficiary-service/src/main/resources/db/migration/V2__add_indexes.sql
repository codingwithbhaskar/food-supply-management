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
CREATE INDEX idx_beneficiaries_category ON beneficiaries (category);

-- findByEligibilityStatus and countByEligibilityStatus
CREATE INDEX idx_beneficiaries_eligibility_status ON beneficiaries (eligibility_status);

-- findByLocationIgnoreCase
CREATE INDEX idx_beneficiaries_location_lower ON beneficiaries (LOWER(location));

-- The duplicate check: existsByNameIgnoreCaseAndContactNumber(AndIdNot).
-- There is no unique constraint behind it on purpose -- contact_number is
-- optional, and the rule is enforced in the service -- so this index is what
-- keeps the check from scanning the table on every create and update.
CREATE INDEX idx_beneficiaries_name_lower_contact ON beneficiaries (LOWER(name), contact_number);

-- No index on is_active, for the same reason as food_items.
