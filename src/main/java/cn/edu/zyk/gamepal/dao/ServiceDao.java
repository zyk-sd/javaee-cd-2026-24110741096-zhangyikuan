package cn.edu.zyk.gamepal.dao;

import cn.edu.zyk.gamepal.entity.GameService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceDao {

    public GameService findById(Connection conn, long id) throws SQLException {
        String sql = "SELECT id, game, service_type, duration_min, price, description, status "
                + "FROM game_service WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                GameService s = new GameService();
                s.setId(rs.getLong("id"));
                s.setGame(rs.getString("game"));
                s.setServiceType(rs.getString("service_type"));
                s.setDurationMin(rs.getInt("duration_min"));
                s.setPrice(rs.getBigDecimal("price"));
                s.setDescription(rs.getString("description"));
                s.setStatus(rs.getInt("status"));
                return s;
            }
        }
    }

    public List<GameService> listByGame(Connection conn, String game) throws SQLException {
        String sql = "SELECT id, game, service_type, duration_min, price, description, status "
                + "FROM game_service WHERE game = ? AND status = 1 ORDER BY price ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, game);
            try (ResultSet rs = ps.executeQuery()) {
                List<GameService> list = new ArrayList<>();
                while (rs.next()) {
                    GameService s = new GameService();
                    s.setId(rs.getLong("id"));
                    s.setGame(rs.getString("game"));
                    s.setServiceType(rs.getString("service_type"));
                    s.setDurationMin(rs.getInt("duration_min"));
                    s.setPrice(rs.getBigDecimal("price"));
                    s.setDescription(rs.getString("description"));
                    s.setStatus(rs.getInt("status"));
                    list.add(s);
                }
                return list;
            }
        }
    }
}
