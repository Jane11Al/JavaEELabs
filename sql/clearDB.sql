truncate table track, album, artist restart identity cascade;

alter sequence seq_artist restart with 1;
alter sequence seq_album  restart with 1;
alter sequence seq_track  restart with 1;