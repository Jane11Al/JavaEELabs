SELECT a.title    AS album_title,
       t.title    AS track_title,
       t.duration AS duration
FROM   album a
           JOIN   track t  ON t.album_id = a.id
    AND t.duration >= 5
           LEFT JOIN track t2 ON t2.album_id = t.album_id
    AND t2.duration >= 5
    AND t2.duration < t.duration
GROUP BY a.id, a.title, t.id, t.title, t.duration
HAVING COUNT(t2.id) = 0
ORDER BY a.title