-- Demo logins. The password is Demo@123 for all of them.
-- Each hash is different, because BCrypt adds something random to every password.
INSERT INTO app_user (name, email, password_hash, role, patient_id) VALUES
    ('Anita',  'anita@careflow.demo',  '$2a$10$80WhUubxLhJaAh53pnicW.PPdrX3KdEqXzqGyeYBjWSyVZpr1o7QS', 'COORDINATOR', NULL),
    ('Ravi',   'ravi@careflow.demo',   '$2a$10$.A4WZXx0wvM.7ewHw4JL6ecSgZGpHlATTBd9C5Bw.jzndgu7QQ6uC', 'PATIENT', 1),
    ('Meera',  'meera@careflow.demo',  '$2a$10$rc6egY6c1T2oZxSOfnP5duiS3i88bZo7v3AKJe2X0x7T61TDeeQuK', 'PATIENT', 2);
