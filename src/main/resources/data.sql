-- Mock data for local testing. Runs after schema.sql on every startup.
-- Ids are set explicitly so they can be used in requests (X-User-Id header, path ids).
--
-- Who to act as (X-User-Id):
--   1 Anna de Vries     teacher
--   2 Mark Jansen       teacher
--   3 Sophie Bakker     parent of Lotte and Daan
--   4 Tom Bakker        parent of Lotte and Daan
--   5 Fatima El Amrani  parent of Noah and Sem
--   6 Peter Visser      parent of Emma

-- Person types ---------------------------------------------------------------

INSERT INTO T_PERSON_TYPES (id, role) VALUES
    (1, 'TEACHER'),
    (2, 'PARENT'),
    (3, 'CHILD');

-- Persons --------------------------------------------------------------------

INSERT INTO T_PERSONS (id, first_name, last_name, person_type_id) VALUES
    -- Teachers
    (1, 'Anna', 'de Vries', 1),
    (2, 'Mark', 'Jansen', 1),
    -- Parents
    (3, 'Sophie', 'Bakker', 2),
    (4, 'Tom', 'Bakker', 2),
    (5, 'Fatima', 'El Amrani', 2),
    (6, 'Peter', 'Visser', 2),
    -- Children
    (7, 'Lotte', 'Bakker', 3),
    (8, 'Daan', 'Bakker', 3),
    (9, 'Noah', 'El Amrani', 3),
    (10, 'Sem', 'El Amrani', 3),
    (11, 'Emma', 'Visser', 3);

-- Users: teachers and parents log in, children don't. User id = person id.

INSERT INTO T_USERS (id, email, person_id) VALUES
    (1, 'anna.devries@school.example', 1),
    (2, 'mark.jansen@school.example', 2),
    (3, 'sophie.bakker@mail.example', 3),
    (4, 'tom.bakker@mail.example', 4),
    (5, 'fatima.elamrani@mail.example', 5),
    (6, 'peter.visser@mail.example', 6);

-- Parent-child relations -----------------------------------------------------

INSERT INTO T_PARENT_CHILD (parent_id, child_id) VALUES
    -- Lotte and Daan are siblings with two parents
    (3, 7),
    (4, 7),
    (3, 8),
    (4, 8),
    -- Noah and Sem are siblings with one parent
    (5, 9),
    (5, 10),
    -- Emma has one parent
    (6, 11);

-- Conferences ----------------------------------------------------------------

INSERT INTO T_CONFERENCES (id, conference_date, start_time, end_time) VALUES
    -- Evening 1: 10-minute conversations, one per slot
    (1, DATE '2026-12-10', TIME '18:00:00', TIME '20:00:00'),
    -- Evening 2: 15-minute conversations, two per slot
    (2, DATE '2026-12-17', TIME '19:00:00', TIME '20:00:00');

-- Time slots -----------------------------------------------------------------

INSERT INTO T_TIME_SLOTS (id, conference_id, starts_at, duration_minutes, max_conversations) VALUES
    -- Evening 1: 18:00-20:00 in 10-minute slots.
    -- The 19:00 slot was removed by the teacher for a break.
    (1, 1, TIMESTAMP '2026-12-10 18:00:00', 10, 1),
    (2, 1, TIMESTAMP '2026-12-10 18:10:00', 10, 1),
    (3, 1, TIMESTAMP '2026-12-10 18:20:00', 10, 1),
    (4, 1, TIMESTAMP '2026-12-10 18:30:00', 10, 1),
    (5, 1, TIMESTAMP '2026-12-10 18:40:00', 10, 1),
    (6, 1, TIMESTAMP '2026-12-10 18:50:00', 10, 1),
    (7, 1, TIMESTAMP '2026-12-10 19:10:00', 10, 1),
    (8, 1, TIMESTAMP '2026-12-10 19:20:00', 10, 1),
    (9, 1, TIMESTAMP '2026-12-10 19:30:00', 10, 1),
    (10, 1, TIMESTAMP '2026-12-10 19:40:00', 10, 1),
    (11, 1, TIMESTAMP '2026-12-10 19:50:00', 10, 1),
    -- Evening 2: 19:00-20:00 in 15-minute slots, two conversations each
    (12, 2, TIMESTAMP '2026-12-17 19:00:00', 15, 2),
    (13, 2, TIMESTAMP '2026-12-17 19:15:00', 15, 2),
    (14, 2, TIMESTAMP '2026-12-17 19:30:00', 15, 2),
    (15, 2, TIMESTAMP '2026-12-17 19:45:00', 15, 2);

-- Bookings -------------------------------------------------------------------

INSERT INTO T_TIME_SLOTS_BOOKINGS (id, time_slot_id, conference_id, child_id) VALUES
    -- Evening 1
    (1, 1, 1, 7),   -- Lotte at 18:00
    (2, 2, 1, 8),   -- Daan at 18:10, right after his sister
    (3, 4, 1, 9),   -- Noah at 18:30
    -- Evening 2
    (4, 12, 2, 11), -- Emma at 19:00
    (5, 12, 2, 9),  -- Noah at 19:00: this slot is now full (2/2)
    (6, 13, 2, 10); -- Sem at 19:15
    -- Not booked yet: Sem and Emma on evening 1; Lotte and Daan on evening 2

INSERT INTO T_TIME_SLOTS_BOOKING_ATTENDANTS (id, time_slot_booking_id, parent_id) VALUES
    (1, 1, 3), -- Sophie and Tom both come for Lotte
    (2, 1, 4),
    (3, 2, 3), -- only Sophie comes for Daan
    (4, 3, 5),
    (5, 4, 6),
    (6, 5, 5),
    (7, 6, 5);

-- Explicit ids don't advance the identity counters, so move them past the mock
-- data. Otherwise the first insert from the API would collide with id 1.

ALTER TABLE T_PERSON_TYPES ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_PERSONS ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_USERS ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_CONFERENCES ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_CONFERENCE_TEACHERS ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_TIME_SLOTS ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_TIME_SLOTS_BOOKINGS ALTER COLUMN id RESTART WITH 100;
ALTER TABLE T_TIME_SLOTS_BOOKING_ATTENDANTS ALTER COLUMN id RESTART WITH 100;
