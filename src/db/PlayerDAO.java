package db;

import java.sql.*;

public class PlayerDAO {
    public int findOrCreate (String username) throws SQLException{
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT player_id FROM players WHERE username = ?")){
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()){
                        return rs.getInt(1);
                    }
                }
            }   
            try (PreparedStatement ps = c.prepareStatement(
                   "INSERT INTO players (username) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    return keys.getInt(1);
                }
            }
        }
    }
}