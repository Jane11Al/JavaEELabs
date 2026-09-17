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
        String sql = "INSERT INTO artist (name) VALUES (?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Добавлен исполнитель " + rs.getLong(1) + "\n");
            }
        }
    }

    static void updateArtist(Connection conn, long id, String newName) throws SQLException {
        String sql = "UPDATE artist SET name = ? WHERE id = ?";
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
        SELECT setval('seq_artist', COALESCE(MAX(id), 0) + 1, false)
        FROM   artist
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
        }
    }

    static void deleteArtist(Connection conn, long id) throws SQLException {
        String sql = "DELETE FROM artist WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                resetSequence(conn);
                System.out.println("Исполнитель удалён -" + id + "\n");
            } else {
                System.out.println("Исполнитель " + id + " не найден! \n");
            }
        }
    }

    static void printArtists(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM artist ORDER BY id")) {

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