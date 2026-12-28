CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(200) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,   -- never the password itself
    role          VARCHAR(20)  NOT NULL,
    patient_id    BIGINT,                  -- a patient id from care-core, so no foreign key
    CONSTRAINT uq_user_email UNIQUE (email),
    CONSTRAINT ck_user_role CHECK (role IN ('COORDINATOR', 'PATIENT')),
    -- A patient must be linked to a record. A coordinator must not be.
    CONSTRAINT ck_user_patient CHECK ((role = 'PATIENT') = (patient_id IS NOT NULL))
);
