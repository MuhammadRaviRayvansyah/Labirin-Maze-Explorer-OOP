package db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreDAO {
    private PlayerDAO playerDAO = new PlayerDAO();

    public void save (String username, String level, int waktu, int langkah, int skor) throws SQLException {
        try (Connection c = DBConnection.getConnection()){
            int playerID = playerDAO.findOrCreate(username);
            try(PreparedStatement ps = c.prepareStatement(
                "INSERT INTO game_scores (player_id, level, waktu, langkah, skor) VALUES (?, ?, ?, ?, ?)"
            )) {
                ps.setInt(1, playerID);
                ps.setString(2, level);
                ps.setInt(3, waktu);
                ps.setInt(4, langkah);
                ps.setInt(5, skor);
                ps.executeUpdate();
            }
        }
    }

    public List<Object[]> getTopScores (String level, int limit) throws SQLException {
        boolean semua = level == null || level.equals("SEMUA");
        String sql = "SELECT p.username, g.level, g.waktu, g.langkah, g.skor "
                   + "FROM game_scores g JOIN players p ON p.player_id = g.player_id "
                   + (semua ? "" : "WHERE g.level = ? ")
                   + "ORDER BY g.skor DESC, g.waktu ASC LIMIT ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (!semua) {
                ps.setString(i++, level);
            }
            ps.setInt(i, limit);
            return bacaBaris(ps);
        }
    }

    public List<Object[]> getHistory (String username) throws SQLException {
        String sql = "SELECT p.username, g.level, g.waktu, g.langkah, g.skor "
                   + "FROM game_scores g JOIN players p ON p.player_id = g.player_id "
                   + "WHERE p.username = ? ORDER BY g.score_id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            return bacaBaris(ps);
        }
    }


    private List<Object[]> bacaBaris (PreparedStatement ps) throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            int no = 1;
            while (rs.next()) {
                hasil.add(new Object[]{
                    no++,
                    rs.getString("username"),
                    rs.getString("level"),
                    rs.getInt("waktu"),
                    rs.getInt("langkah"),
                    rs.getInt("skor")
                });
            }
        }
        return hasil;
    }
}