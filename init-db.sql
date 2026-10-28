-- ============================================================
--  Creates one database per service.
--
--  This file runs ONCE, automatically, the very first time the
--  postgres container starts with an empty data volume. Docker
--  looks inside /docker-entrypoint-initdb.d/ and executes every
--  .sql file it finds there.
--
--  IMPORTANT: it will NOT run again on later `docker compose up`
--  calls, because by then the volume already has data. If you
--  ever change this file you must delete the volume first:
--      docker compose down -v
--  (the -v flag deletes the volume, and all your data with it)
-- ============================================================

CREATE DATABASE food_item_db;
CREATE DATABASE beneficiary_db;
CREATE DATABASE inventory_db;
CREATE DATABASE distribution_db;
CREATE DATABASE procurement_db;
CREATE DATABASE nutrition_programme_db;
CREATE DATABASE quality_wastage_db;

-- reporting-service has no database of its own. It holds no
-- data; it only calls the other seven services and combines
-- what they return.
