-- Puts the demo back to the start: no gaps, no tasks, original events.
-- The services can keep running.
USE core_db;

-- Workbench blocks some deletes by default. Allow them for this script only.
SET @old_safe_updates = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

DELETE FROM task;
DELETE FROM care_gap;
-- Newest first, because a new event may point to another new event.
DELETE FROM care_event WHERE id >= 100 ORDER BY id DESC;
UPDATE care_event SET status = 'NOT_BOOKED' WHERE id IN (2, 12);
UPDATE care_event SET status = 'BOOKED' WHERE id = 7;

SET SQL_SAFE_UPDATES = @old_safe_updates;
