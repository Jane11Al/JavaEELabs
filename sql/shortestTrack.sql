select a.title    as album_title,
       t.title    as track_title,
       t.duration as duration
from   album a
           join   track t  on t.album_id = a.id
    and t.duration >= 5
           left join track t2 on t2.album_id = t.album_id
    and t2.duration >= 5
    and t2.duration < t.duration
group by a.id, a.title, t.id, t.title, t.duration
having count(t2.id) = 0
order by a.title