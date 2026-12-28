package cn.edu.zyk.gamepal.dao;

import cn.edu.zyk.gamepal.entity.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao {

    public void insert(Connection conn, long orderId, long userId, long companionId,
                       int score, String content, String tags, int anonymous) throws SQLException {
        String sql = "INSERT INTO review (order_id, user_id, companion_id, score, content, tags, anonymous) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, userId);
            ps.setLong(3, companionId);
            ps.setInt(4, score);
            ps.setString(5, content);
            ps.setString(6, tags);
            ps.setInt(7, anonymous);
            ps.executeUpdate();
        }
    }

    public Review findByOrderId(Connection conn, long orderId) throws SQLException {
        String sql = "SELECT r.*, u.nickname AS user_nickname "
                + "FROM review r JOIN sys_user u ON u.id = r.user_id "
                + "WHERE r.order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Review> listByCompanion(Connection conn, long companionId) throws SQLException {
        String sql = "SELECT r.*, u.nickname AS user_nickname "
                + "FROM review r JOIN sys_user u ON u.id = r.user_id "
                + "WHERE r.companion_id = ? "
                + "ORDER BY r.create_time DESC LIMIT 50";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, companionId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Review> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    /** 返回 5/4/3/2/1 各星级数量，用于渲染评分分布条。 */
    public int[] countByScore(Connection conn, long companionId) throws SQLException {
        int[] buckets = new int[5]; // index 0 => score 1
        String sql = "SELECT score, COUNT(1) FROM review WHERE companion_id = ? GROUP BY score";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, companionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int s = rs.getInt(1);
                    if (s >= 1 && s <= 5) buckets[s - 1] = rs.getInt(2);
                }
            }
        }
        return buckets;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setOrderId(rs.getLong("order_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setCompanionId(rs.getLong("companion_id"));
        r.setScore(rs.getInt("score"));
        r.setContent(rs.getString("content"));
        r.setTags(rs.getString("tags"));
        r.setAnonymous(rs.getInt("anonymous"));
        r.setReply(rs.getString("reply"));
        Timestamp rt = rs.getTimestamp("reply_time");
        r.setReplyTime(rt == null ? null : rt.toLocalDateTime());
        Timestamp ct = rs.getTimestamp("create_time");
        r.setCreateTime(ct == null ? null : ct.toLocalDateTime());
        r.setUserNickname(rs.getString("user_nickname"));
        return r;
    }
}
