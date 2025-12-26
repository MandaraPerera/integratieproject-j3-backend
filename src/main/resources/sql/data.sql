INSERT INTO players (id, username, email, first_name, last_name, birth_date, country, gender, library_id)
VALUES
('11111111-1111-1111-1111-111111111111', 'playerone', 'playerone@test.com', 'Player', 'One', DATE '2004-12-24', 'BELGIUM', 'MALE', gen_random_uuid()),
('22222222-2222-2222-2222-222222222222', 'playertwo', 'playertwo@test.com', 'Player', 'Two', DATE '2003-10-16', 'BELGIUM', 'FEMALE', gen_random_uuid()),
('33333333-3333-3333-3333-333333333333', 'playerthree', 'playerthree@test.com', 'Player', 'Three', DATE '2002-08-10', 'BELGIUM', 'MALE', gen_random_uuid()),
('44444444-4444-4444-4444-444444444444', 'playerfour', 'playerfour@test.com', 'Player', 'Four', DATE '2001-06-01', 'BELGIUM', 'FEMALE', gen_random_uuid());