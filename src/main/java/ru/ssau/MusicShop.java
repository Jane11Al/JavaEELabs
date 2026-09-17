package ru.ssau;

import java.sql.*;

class MusicShop {
    private MusicShop() {
    }

    private static final String URL = "jdbc:postgresql://localhost:5432/music_shop";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static void printShortestTracks(Connection conn) throws SQLException {
        String sql = """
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
                """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
             System.out.println();
             System.out.println("Самая короткая композиция каждого альбома:");
             while (rs.next()) {
                System.out.println("  «" + rs.getString("track_title") + "» — "
                        + rs.getInt("duration") + " сек, " + "альбом «"
                        + rs.getString("album_title") + "»");
             }
             System.out.println();
        }
    }

    static void insertArtist(Connection conn, String name) throws SQLException {
        String sql = "insert into artist (name) values (?) returning id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Добавлен исполнитель " + rs.getLong(1) + "\n");
            }
        }
    }

    static void updateArtist(Connection conn, long id, String newName) throws SQLException {
        String sql = "update artist set name = ? where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setLong(2, id);
            if (ps.executeUpdate() > 0) {
                System.out.println("Имя обновлено! \n");
            } else {
                System.out.println("Исполнитель " + id + " не найден! \n");
            }
        }
    }

    private static void resetSequence(Connection conn) throws SQLException {
        String sql = """
        select setval('seq_artist', coalesce(max(id), 0) + 1, false)
        from   artist
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
        }
    }

    static void deleteArtist(Connection conn, long id) throws SQLException {
        String sql = "delete from artist where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                resetSequence(conn);
                System.out.println("Исполнитель удалён - " + id + "\n");
            } else {
                System.out.println("Исполнитель " + id + " не найден! \n");
            }
        }
    }

    static void printArtists(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("select id, name from artist order by id")) {

            System.out.println();
            System.out.println("Список исполнителей:");
            while (rs.next()) {
                long id = rs.getLong("id");
                System.out.println("  " + id + ". " + rs.getString("name"));
            }
            System.out.println();
        }
    }
}