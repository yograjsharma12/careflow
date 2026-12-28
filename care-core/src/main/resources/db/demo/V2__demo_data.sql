-- Made-up patients. The demo treats 20 January 2027 as "today".
INSERT INTO patient (id, code, name, date_of_birth) VALUES
    (1, 'P1', 'Ravi',  '1978-04-12'),
    (2, 'P2', 'Meera', '1985-09-30'),
    (3, 'P3', 'Kabir', '1991-02-17');

-- Ravi: three things were missed (events 2, 3 and 5).
INSERT INTO care_event (id, patient_id, type, status, description, source, event_date, related_event_id) VALUES
    (1, 1, 'CONSULTATION', 'COMPLETED',        'GP consultation',        'GP clinic',      '2027-01-03', NULL),
    (2, 1, 'REFERRAL',     'NOT_BOOKED',       'Referral to cardiology', 'GP clinic',      '2027-01-03', 1),
    (3, 1, 'TEST',         'RESULT_AVAILABLE', 'Blood test',             'Diagnostic lab', '2027-01-08', 1),
    (4, 1, 'PHARMACY',     'COMPLETED',        'Prescription collected', 'Pharmacy',       '2027-01-07', 1),
    (5, 1, 'APPOINTMENT',  'MISSED',           'Follow-up visit',        'GP clinic',      '2027-01-14', 1);

-- Meera: everything was followed up, so no gap should ever appear.
INSERT INTO care_event (id, patient_id, type, status, description, source, event_date, related_event_id) VALUES
    (6,  2, 'CONSULTATION', 'COMPLETED',        'GP consultation',         'GP clinic',          '2027-01-02', NULL),
    (7,  2, 'REFERRAL',     'BOOKED',           'Referral to dermatology', 'GP clinic',          '2027-01-02', 6),
    (8,  2, 'TEST',         'RESULT_AVAILABLE', 'Blood test',              'Diagnostic lab',     '2027-01-06', 6),
    (9,  2, 'CONSULTATION', 'COMPLETED',        'Test result review',      'GP clinic',          '2027-01-08', 8),
    (10, 2, 'APPOINTMENT',  'COMPLETED',        'Dermatology visit',       'Dermatology clinic', '2027-01-09', 7);

-- Kabir: only the test result (event 13) is late. The referral is just 4 days old.
INSERT INTO care_event (id, patient_id, type, status, description, source, event_date, related_event_id) VALUES
    (11, 3, 'CONSULTATION', 'COMPLETED',        'GP consultation',           'GP clinic',      '2027-01-10', NULL),
    (12, 3, 'REFERRAL',     'NOT_BOOKED',       'Referral to physiotherapy', 'GP clinic',      '2027-01-16', 11),
    (13, 3, 'TEST',         'RESULT_AVAILABLE', 'X-ray',                     'Diagnostic lab', '2027-01-12', 11);

-- The ids above were set by hand, so start new ones after them.
ALTER TABLE patient AUTO_INCREMENT = 100;
ALTER TABLE care_event AUTO_INCREMENT = 100;
