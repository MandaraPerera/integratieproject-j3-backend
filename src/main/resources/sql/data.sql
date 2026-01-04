INSERT INTO games (id, name, description, category, min_players, max_players, image_url, url, is_active, amount, currency)
VALUES
(gen_random_uuid(), 'Connect Four', 'Two-player vertical grid game where discs drop into columns to connect four in a row.', 'strategy', 1, 2, '/connect-four.webp', 'http://connect-four.com/game/', false, '2.99', 'EUR'),
(gen_random_uuid(), 'Mastermind', 'Two-player code-breaking game where one sets a secret pattern and the other deduces it with feedback.', 'logic',1, 2, '/mastermind.webp', 'http://mastermind.com/game/', false, '4.99', 'EUR'),
(gen_random_uuid(), 'Stratego', 'Two-player strategy board game where hidden ranks battle to capture the opponent’s flag.', 'strategy',1, 2, '/stratego.webp', 'http://stratego.com/game/', false, '6.99', 'EUR'),
(gen_random_uuid(), 'Catan', 'Multiplayer resource-trading board game where you build settlements and roads to reach victory points.', 'trading',1, 4, '/catan.webp', 'http://catan.com/game/', false, '9.99', 'EUR'),
(gen_random_uuid(), 'Uno', 'Multiplayer card-shedding game where you match color or number and play action cards to empty your hand.', 'cards',1, 10, '/uno.webp', 'http://uno.com/game/', false, '3.99', 'EUR');

INSERT INTO libraries (id, player_id)
VALUES
('11111111-1111-1111-1111-111111111111', '11111111-1111-1111-1111-111111111111'),
('22222222-2222-2222-2222-222222222222', '22222222-2222-2222-2222-222222222222'),
('33333333-3333-3333-3333-333333333333', '33333333-3333-3333-3333-333333333333'),
('44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444'),
('55555555-5555-5555-5555-555555555555', '55555555-5555-5555-5555-555555555555');

INSERT INTO players (id, username, email, first_name, last_name, birth_date, country, gender, library_id)
VALUES
('11111111-1111-1111-1111-111111111111', 'playerone', 'playerone@test.com', 'Player', 'One', DATE '2004-12-24', 'BELGIUM', 'MALE', '11111111-1111-1111-1111-111111111111'),
('22222222-2222-2222-2222-222222222222', 'playertwo', 'playertwo@test.com', 'Player', 'Two', DATE '2003-10-16', 'BELGIUM', 'FEMALE', '22222222-2222-2222-2222-222222222222'),
('33333333-3333-3333-3333-333333333333', 'playerthree', 'playerthree@test.com', 'Player', 'Three', DATE '2002-08-10', 'BELGIUM', 'MALE', '33333333-3333-3333-3333-333333333333'),
('44444444-4444-4444-4444-444444444444', 'playerfour', 'playerfour@test.com', 'Player', 'Four', DATE '2001-06-01', 'BELGIUM', 'FEMALE', '44444444-4444-4444-4444-444444444444'),
('55555555-5555-5555-5555-555555555555', 'moderator', 'moderator@test.com', 'Moderator', 'One', DATE '2001-06-01', 'BELGIUM', 'FEMALE', '55555555-5555-5555-5555-555555555555');