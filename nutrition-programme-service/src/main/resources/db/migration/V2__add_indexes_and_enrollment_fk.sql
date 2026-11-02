-- V2: indexes for the queries the repositories actually run.
--
-- V1 created no indexes beyond the primary keys and unique constraints, so
-- every filter was a sequential scan. At today's row counts Postgres will
-- still choose a scan and these will sit unused; they exist so the access
-- pattern stays sound as the tables grow, and so EXPLAIN shows intent.
--
-- Columns are indexed only where a repository method filters on them.
-- Composite indexes are ordered to match the query: equality column first.

-- findByStatus and countByStatus
CREATE INDEX idx_nutrition_programmes_status ON nutrition_programmes (status);

-- findByCategory
CREATE INDEX idx_nutrition_programmes_category ON nutrition_programmes (category);

-- existsByProgrammeNameIgnoreCase(AndIdNot)
CREATE INDEX idx_nutrition_programmes_name_lower ON nutrition_programmes (LOWER(programme_name));

-- programme_id gets no index of its own: uk_programme_enrollments_programme_beneficiary
-- already indexes it as the leading column, which serves findByProgrammeId,
-- countByProgrammeId, findByProgrammeIdAndStatus and the duplicate check.
CREATE INDEX idx_programme_enrollments_beneficiary_id ON programme_enrollments (beneficiary_id);
CREATE INDEX idx_programme_enrollments_status ON programme_enrollments (status);

-- Enrollments and programmes live in the same database, so unlike the
-- beneficiary_id in this table -- which belongs to another service -- this
-- reference can actually be enforced. Nothing previously stopped an
-- enrollment pointing at a programme that had been deleted.
--
-- Deliberately not ON DELETE CASCADE. Deleting a programme that still has
-- enrollments now fails, and GlobalExceptionHandler turns that into 409,
-- rather than silently discarding enrolment history. DELETE of a programme
-- with no enrollments is unaffected.
--
-- If this migration fails on startup with a foreign key violation, the table
-- already contains orphan rows; the deployment notes have the query to find
-- them. Flyway will stop here and the service will not start, which is the
-- intended behaviour -- it is safer than deleting rows automatically.
ALTER TABLE programme_enrollments
    ADD CONSTRAINT fk_programme_enrollments_programme
    FOREIGN KEY (programme_id) REFERENCES nutrition_programmes (id);
