create sequence seq_artist start with 1 increment by 1;
create sequence seq_album start with 1 increment by 1;
create sequence seq_track start with 1 increment by 1;

create table artist
(
    id   bigint primary key default nextval('seq_artist'),
    name varchar(100) not null unique
);

create table album
(
    id        bigint primary key default nextval('seq_album'),
    title     varchar(150) not null,
    genre     varchar(60)  not null,
    artist_id bigint       not null,
    constraint fk_album_artist
        foreign key (artist_id) references artist (id) on delete cascade,
    constraint uq_album_title_artist unique (title, artist_id)
);

create table track
(
    id       bigint primary key default nextval('seq_track'),
    title    varchar(150) not null,
    duration int          not null,
    album_id bigint       not null,
    constraint fk_track_album
        foreign key (album_id) references album (id) on delete cascade,
    constraint chk_track_duration check (duration > 0)
);

insert into artist (name)
values ('kai angel'),
       ('san-z'),
       ('pastel ghost'),
       ('ariana grande'),
       ('валерий меладзе');

insert into album (title, genre, artist_id)
values ('shh...', 'indie pop', 1),
       ('hyper commission', 'soundtrack', 2),
       ('abyss', 'electronic', 3),
       ('sweetener', 'pop', 4),
       ('the best', 'pop', 5);

insert into track (title, duration, album_id)
values ('tv', 251, 1),
       ('1 more', 181, 1),
       ('limousine music', 201, 1),
       ('flowers', 201, 1),
       ('mulholland', 191, 1),

       ('link up', 354, 2),
       ('damidami', 219, 2),
       ('original me', 170, 2),
       ('tiny giant', 68, 2),
       ('stars align', 241, 2),

       ('clouds', 250, 3),
       ('dark beach', 453, 3),
       ('lilacs', 453, 3),
       ('abyss', 352, 3),
       ('shadows', 459, 3),

       ('everytime', 301, 4),
       ('rem', 354, 4),
       ('breathin', 319, 4),
       ('goodnight n go', 383, 4),
       ('god is a woman', 357, 4),

       ('сэра', 312, 5),
       ('небеса', 515, 5),
       ('иностранец', 396, 5),
       ('самба белого мотылька', 387, 5),
       ('магдалина', 502, 5);