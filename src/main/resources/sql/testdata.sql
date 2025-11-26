INSERT INTO games (game_id, name, description, image, url, active)
VALUES (gen_random_uuid(), 'Minecraft', 'Heel veel blokjes bouwen.','https://placehold.co/500/935b98/white/jpg', '/game/1', true),
       (gen_random_uuid(), 'Mario','Racen!', 'https://placehold.co/500/935b98/white/jpg','/game/2', true),
       (gen_random_uuid(), 'Monopoly', 'Geld verdienen en huizen en hotels bouwen.','https://placehold.co/500/935b98/white/jpg', '/game/3', true),
       (gen_random_uuid(), '4 op een rij','Titel spreekt voor zich.', 'https://placehold.co/500/935b98/white/jpg','/game/4', false),
       (gen_random_uuid(), 'Dammen', 'Bemachtig alle speelstukken van je tegenstander.','https://placehold.co/500/935b98/white/jpg', '/game/5', true);