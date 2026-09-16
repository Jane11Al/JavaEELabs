package ru.ssau;

import java.sql.*;

public class MusicShop {

    private static final String URL = "jdbc:postgresql://localhost:5432/music_shop";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void printShortestTracks(Connection conn) throws SQLException {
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

            System.out.println("\n--- Самая короткая композиция каждого альбома ---");
            System.out.printf("%-30s | %-30s | %s%n", "АЛЬБОМ", "КОМПОЗИЦИЯ", "СЕК");
            System.out.println("-".repeat(80));

            while (rs.next()) {
                System.out.printf("%-30s | %-30s | %d%n",
                        rs.getString("album_title"),
                        rs.getString("track_title"),
                        rs.getInt("duration"));
            }
            System.out.println();
        }
    }

    public static void insertArtist(Connection conn, String name) throws SQLException {
        String sql = "INSERT INTO artist (name) VALUES (?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Добавлен исполнитель, id = " + rs.getLong(1) + "\n");
            }
        }
    }

    public static void updateArtist(Connection conn, long id, String newName) throws SQLException {
        String sql = "UPDATE artist SET name = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setLong(2, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Обновлено строк: " + rows + "\n");
            else System.out.println("Исполнитель с id = " + id + " не найден\n");
        }
    }

    public static void deleteArtist(Connection conn, long id) throws SQLException {
        String sql = "DELETE FROM artist WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Удалено строк: " + rows + "\n");
            else System.out.println("Исполнитель с id = " + id + " не найден\n");
        }
    }

    public static void printArtists(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM artist ORDER BY id")) {

            System.out.println("\nСписок исполнителей:");
            System.out.printf("%-5s | %s%n", "ID", "ИМЯ");
            System.out.println("-".repeat(40));
            while (rs.next()) {
                System.out.printf("%-5d | %s%n",
                        rs.getLong("id"), rs.getString("name"));
            }
            System.out.println();
        }
    }
}