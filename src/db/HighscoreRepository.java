package db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HighscoreRepository {

    public static void saveScore(String playerName, int score) {
    String sql = """
        INSERT INTO highscores (player_name, score)
        VALUES (?, ?)
        ON DUPLICATE KEY UPDATE
            score = GREATEST(score, VALUES(score))
        """;

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, playerName);
        ps.setInt(2, score);
        ps.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }
}


    public static List<String> getTop10Lines() {
        String sql = """
            SELECT player_name, score
            FROM highscores
            ORDER BY score DESC, created_at ASC
            LIMIT 10
        """;

        List<String> result = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String name = rs.getString("player_name");
                int score = rs.getInt("score");
                result.add(name + " - " + score);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
