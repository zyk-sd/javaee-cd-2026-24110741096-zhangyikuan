package cn.edu.zyk.gamepal.dao;

import cn.edu.zyk.gamepal.entity.Companion;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 陪玩师 DAO。 */
public class CompanionDao {

    public List<Companion> search(Connection conn, String game, String keyword, String sort,
                                  int page, int size) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT c.id, c.user_id, u.nickname, c.game, c.rank_level, c.price_per_round, "
          + "       c.rating, c.order_count, c.review_count, c.intro "
          + "FROM companion c JOIN sys_user u ON u.id = c.user_id "
          + "WHERE c.audit_status = 1 AND u.status = 1 ");
        List<Object> params = new ArrayList<>();

        if (game != null && !game.trim().isEmpty()) {
            sql.append("AND c.game = ? ");
            params.add(game.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (u.nickname LIKE ? OR c.game LIKE ? OR c.intro LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        if ("price".equals(sort)) {
            sql.append("ORDER BY c.price_per_round ASC ");
        } else {
            sql.append("ORDER BY c.rating DESC, c.order_count DESC ");
        }
        sql.append("LIMIT ?, ?");
        params.add((page - 1) * size);
        params.add(size);

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Companion> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    public int count(Connection conn, String game, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(1) FROM companion c JOIN sys_user u ON u.id = c.user_id "
          + "WHERE c.audit_status = 1 AND u.status = 1 ");
        List<Object> params = new ArrayList<>();
        if (game != null && !game.trim().isEmpty()) {
            sql.append("AND c.game = ? ");
            params.add(game.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (u.nickname LIKE ? OR c.game LIKE ? OR c.intro LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Companion findById(Connection conn, long id) throws SQLException {
        String sql = "SELECT c.id, c.user_id, u.nickname, c.game, c.rank_level, "
                + "c.price_per_round, c.rating, c.order_count, c.review_count, c.intro, c.audit_status, c.create_time "
                + "FROM companion c JOIN sys_user u ON u.id = c.user_id WHERE c.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapRow(rs);
            }
        }
    }

    public Companion findByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT c.id, c.user_id, u.nickname, c.game, c.rank_level, "
                + "c.price_per_round, c.rating, c.order_count, c.review_count, c.intro, c.audit_status "
                + "FROM companion c JOIN sys_user u ON u.id = c.user_id WHERE c.id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 同事务内重算评分聚合。 */
    public void refreshRating(Connection conn, long companionId) throws SQLException {
        String sql = "UPDATE companion c SET "
                + "rating = (SELECT ROUND(AVG(score), 2) FROM review WHERE companion_id = c.id), "
                + "review_count = (SELECT COUNT(1) FROM review WHERE companion_id = c.id) "
                + "WHERE c.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, companionId);
            ps.executeUpdate();
        }
    }

    private Companion mapRow(ResultSet rs) throws SQLException {
        Companion c = new Companion();
        c.setId(rs.getLong("id"));
        c.setUserId(rs.getLong("user_id"));
        c.setNickname(rs.getString("nickname"));
        c.setGame(rs.getString("game"));
        c.setRankLevel(rs.getString("rank_level"));
        BigDecimal price = rs.getBigDecimal("price_per_round");
        if (price != null) c.setPricePerRound(price);
        BigDecimal rating = rs.getBigDecimal("rating");
        if (rating != null) c.setRating(rating);
        c.setOrderCount(rs.getInt("order_count"));
        c.setReviewCount(rs.getInt("review_count"));
        c.setIntro(rs.getString("intro"));
        if (rs.getMetaData().getColumnCount() >= 9) {
            c.setAuditStatus(rs.getInt("audit_status"));
        }
        if (rs.getMetaData().getColumnCount() >= 10) {
            Timestamp t = rs.getTimestamp("create_time");
            if (t != null) c.setCreateTime(t.toLocalDateTime());
        }
        return c;
    }
}
