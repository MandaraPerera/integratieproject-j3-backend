INSERT INTO games (game_id, name, description, image, url, active)
VALUES (gen_random_uuid(), 'Minecraft', 'Heel veel blokjes bouwen.','https://placehold.co/500/935b98/white/jpg', '/game/1', true),
       (gen_random_uuid(), 'Mario','Racen!', 'https://placehold.co/500/935b98/white/jpg','/game/2', true),
       (gen_random_uuid(), 'Monopoly', 'Geld verdienen en huizen en hotels bouwen.','https://placehold.co/500/935b98/white/jpg', '/game/3', true),
       (gen_random_uuid(), '4 op een rij','Titel spreekt voor zich.', 'https://placehold.co/500/935b98/white/jpg','/game/4', false),
       (gen_random_uuid(), 'Dammen', 'Bemachtig alle speelstukken van je tegenstander.','https://placehold.co/500/935b98/white/jpg', '/game/5', true);

INSERT INTO players (id, email, name, birth_date, country, gender)
VALUES
-- Speler 1
('11111111-1111-1111-1111-111111111111', 'sam@gmail.com', 'Sam Denis', null, null, null),
-- Speler 2
('22222222-2222-2222-2222-222222222222', 'lisa@mail.com', 'Lisa Peeters', '2002-05-14', 'Belgium', 'FEMALE'),
-- Speler 3
('33333333-3333-3333-3333-333333333333', 'tom@hotmail.com', 'Tom Janssens', null, 'Netherlands', null),
-- Speler 4
('44444444-4444-4444-4444-444444444444', 'john@example.com', 'John Doe', '1998-12-01', null, 'MALE'),
-- Speler 5
('55555555-5555-5555-5555-555555555555', 'eva@gmail.com', 'Eva Dubois', null, null, 'FEMALE');
