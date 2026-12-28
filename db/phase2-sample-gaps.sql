-- Phase 2 only: adds Ravi's 3 gaps by hand, so there is something to close.
-- In phase 3 the rules-service will find them by itself.
-- Safe to run again: it first puts Ravi back to how he started.
USE core_db;

-- Workbench blocks some deletes by default. Allow them for this script only.
SET @old_safe_updates = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

DELETE t FROM task t JOIN care_gap g ON g.id = t.gap_id WHERE g.patient_id = 1;
DELETE FROM care_gap WHERE patient_id = 1;
DELETE FROM care_event WHERE patient_id = 1 AND id >= 100;
UPDATE care_event SET status = 'NOT_BOOKED' WHERE id = 2;

INSERT INTO care_gap (patient_id, event_id, rule_code, status, opened_on) VALUES
    (1, 2, 'PENDING_REFERRAL',   'OPEN', '2027-01-20'),
    (1, 3, 'UNREVIEWED_RESULT',  'OPEN', '2027-01-20'),
    (1, 5, 'MISSED_APPOINTMENT', 'OPEN', '2027-01-20');

INSERT INTO task (gap_id, title, status)
SELECT id,
       CASE rule_code
           WHEN 'PENDING_REFERRAL'  THEN 'Chase the referral booking'
           WHEN 'UNREVIEWED_RESULT' THEN 'Arrange a result review'
           ELSE 'Rebook the follow-up'
       END,
       'OPEN'
FROM care_gap WHERE patient_id = 1;

SET SQL_SAFE_UPDATES = @old_safe_updates;
