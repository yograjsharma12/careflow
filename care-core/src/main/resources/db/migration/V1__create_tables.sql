-- MySQL ignores a foreign key written next to a column (before version 9),
-- so every foreign key here has its own CONSTRAINT line.

CREATE TABLE patient (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20)  NOT NULL,   -- sent to the AI instead of the name
    name          VARCHAR(100) NOT NULL,
    date_of_birth DATE         NOT NULL,
    CONSTRAINT uq_patient_code UNIQUE (code)
);

-- Every touchpoint is one row here, whatever its type.
-- For a test we store only that the result arrived, never the result itself.
CREATE TABLE care_event (
    id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    patient_id       BIGINT       NOT NULL,
    type             VARCHAR(20)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    description      VARCHAR(200) NOT NULL,
    source           VARCHAR(100) NOT NULL,
    doctor_name      VARCHAR(100),
    event_date       DATE         NOT NULL,
    related_event_id BIGINT,
    CONSTRAINT fk_event_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_event_related FOREIGN KEY (related_event_id) REFERENCES care_event (id),
    CONSTRAINT ck_event_type CHECK (type IN
        ('CONSULTATION', 'REFERRAL', 'TEST', 'PHARMACY', 'APPOINTMENT')),
    CONSTRAINT ck_event_status CHECK (status IN
        ('NOT_BOOKED', 'BOOKED', 'COMPLETED', 'MISSED', 'RESULT_AVAILABLE'))
);
CREATE INDEX ix_care_event_patient ON care_event (patient_id, event_date);

CREATE TABLE care_gap (
    id           BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    patient_id   BIGINT      NOT NULL,
    event_id     BIGINT      NOT NULL,
    rule_code    VARCHAR(40) NOT NULL,
    status       VARCHAR(20) NOT NULL,
    opened_on    DATE        NOT NULL,
    closed_on    DATE,
    close_reason VARCHAR(300),
    CONSTRAINT fk_gap_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_gap_event FOREIGN KEY (event_id) REFERENCES care_event (id),
    -- The database itself refuses the same gap twice.
    CONSTRAINT uq_gap_rule_event UNIQUE (rule_code, event_id),
    CONSTRAINT ck_gap_status CHECK (status IN ('OPEN', 'CLOSED'))
);
CREATE INDEX ix_care_gap_patient ON care_gap (patient_id, status);

CREATE TABLE task (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    gap_id      BIGINT       NOT NULL,
    title       VARCHAR(200) NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    owner_id    BIGINT,          -- a user id from auth-service, so no foreign key
    owner_name  VARCHAR(100),
    resolved_at DATETIME(6),     -- in UTC
    CONSTRAINT fk_task_gap FOREIGN KEY (gap_id) REFERENCES care_gap (id),
    CONSTRAINT uq_task_gap UNIQUE (gap_id),
    CONSTRAINT ck_task_status CHECK (status IN ('OPEN', 'RESOLVED'))
);
