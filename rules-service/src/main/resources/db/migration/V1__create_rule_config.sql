CREATE TABLE rule_config (
    id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    rule_code  VARCHAR(40) NOT NULL,
    limit_days INT         NOT NULL,   -- a problem when MORE than this many days have passed
    active     BOOLEAN     NOT NULL,
    CONSTRAINT uq_rule_code UNIQUE (rule_code),
    CONSTRAINT ck_limit_days CHECK (limit_days >= 0)
);

INSERT INTO rule_config (rule_code, limit_days, active) VALUES
    ('MISSED_APPOINTMENT', 0, TRUE),
    ('PENDING_REFERRAL',   7, TRUE),
    ('UNREVIEWED_RESULT',  5, TRUE);
