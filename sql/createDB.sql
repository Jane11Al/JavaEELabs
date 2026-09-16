CREATE SEQUENCE seq_artist START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_album START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE seq_track START WITH 1 INCREMENT BY 1;

CREATE TABLE artist
(
    id   BIGINT PRIMARY KEY DEFAULT nextval('seq_artist'),
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE album
(
    id        BIGINT PRIMARY KEY DEFAULT nextval('seq_album'),
    title     VARCHAR(150) NOT NULL,
    genre     VARCHAR(60)  NOT NULL,
    artist_id BIGINT       NOT NULL,
    CONSTRAINT fk_album_artist
        FOREIGN KEY (artist_id) REFERENCES artist (id) ON DELETE CASCADE,
    CONSTRAINT uq_album_title_artist UNIQUE (title, artist_id)
);

CREATE TABLE track
(
    id       BIGINT PRIMARY KEY DEFAULT nextval('seq_track'),
    title    VARCHAR(150) NOT NULL,
    duration INT          NOT NULL,
    album_id BIGINT       NOT NULL,
    CONSTRAINT fk_track_album
        FOREIGN KEY (album_id) REFERENCES album (id) ON DELETE CASCADE,
    CONSTRAINT chk_track_duration CHECK (duration > 0)
);

INSERT INTO artist (name)
VALUES ('Kai Angel'),
       ('San-Z'),
       ('Pastel Ghost'),
       ('Ariana Grande'),
       ('Валерий Меладзе');

INSERT INTO album (title, genre, artist_id)
VALUES ('Shh...', 'Indie pop', 1),
       ('Hyper Commission', 'Soundtrack', 2),
       ('Abyss', 'Electronic', 3),
       ('Sweetener', 'Pop', 4),
       ('The Best', 'Pop', 5);

INSERT INTO track (title, duration, album_id)
VALUES ('TV', 251, 1),
       ('1 more', 181, 1),
       ('Limousine Music', 201, 1),
       ('Flowers', 201, 1),
       ('Mulholland', 191, 1),

       ('Link up', 354, 2),
       ('DAMIDAMI', 219, 2),
       ('Original Me', 170, 2),
       ('Tiny Giant', 68, 2),
       ('Stars Align', 241, 2),

       ('Clouds', 250, 3),
       ('Dark Beach', 453, 3),
       ('Lilacs', 453, 3),
       ('Abyss', 352, 3),
       ('Shadows', 459, 3),

       ('everytime', 301, 4),
       ('REM', 354, 4),
       ('breathin', 319, 4),
       ('goodnight n go', 383, 4),
       ('God is a woman', 357, 4),

       ('Сэра', 312, 5),
       ('Небеса', 515, 5),
       ('Иностранец', 396, 5),
       ('Самба белого мотылька', 387, 5),
       ('Магдалина', 502, 5);

SELECT a.title    AS album_title,
       t.title    AS track_title,
       t.duration AS duration
FROM album a
         JOIN track t ON t.album_id = a.id
    AND t.duration >= 5
         LEFT JOIN track t2 ON t2.album_id = t.album_id
    AND t2.duration >= 5
    AND t2.duration < t.duration
GROUP BY a.id, a.title, t.id, t.title, t.duration
HAVING COUNT(t2.id) = 0
ORDER BY a.title;