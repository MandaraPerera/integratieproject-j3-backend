INSERT INTO games (id, name, description, min_players, max_players, image_url, url, is_active)
VALUES ('11111111-1111-1111-1111-111111111111', 'Tic Tac Toe', '3 op een rij!', 2,2, 'https://placehold.co/500/935b98/white/jpg', '/game/1', true),
       ('22222222-2222-2222-2222-222222222222', 'Mario','Racen!', 2,4, 'https://placehold.co/500/935b98/white/jpg','/game/2', true),
       ('33333333-3333-3333-3333-333333333333', 'Monopoly', 'Geld verdienen en huizen en hotels bouwen.', 2,4,'https://placehold.co/500/935b98/white/jpg', '/game/3', true),
       ('44444444-4444-4444-4444-444444444444', '4 op een rij','Titel spreekt voor zich.', 2,2, 'https://placehold.co/500/935b98/white/jpg','/game/4', false),
       ('55555555-5555-5555-5555-555555555555', 'Dammen', 'Bemachtig alle speelstukken van je tegenstander.', 2,2,'https://placehold.co/500/935b98/white/jpg', '/game/5', true);

INSERT INTO players (id, email, name, birth_date, country, gender)
VALUES
-- Speler 1
('11111111-1111-1111-1111-111111111111', 'sam@gmail.com', 'Sam Denis', null, null, null),
-- Speler 2
('22222222-2222-2222-2222-222222222222', 'lisa@mail.com', 'Lisa Peeters', '2002-05-14', 'Belgium', null),
-- Speler 3
('33333333-3333-3333-3333-333333333333', 'tom@hotmail.com', 'Tom Janssens', null, 'Netherlands', null),
-- Speler 4
('44444444-4444-4444-4444-444444444444', 'john@example.com', 'John Doe', '1998-12-01', null, null),
-- Speler 5
('55555555-5555-5555-5555-555555555555', 'eva@gmail.com', 'Eva Dubois', null, null, null);
