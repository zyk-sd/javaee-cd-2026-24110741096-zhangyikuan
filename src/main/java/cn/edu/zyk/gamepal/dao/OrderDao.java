package cn.edu.zyk.gamepal.dao;

import cn.edu.zyk.gamepal.entity.Order;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public int countConflict(Connection conn, long companionId,
                             LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "SELECT COUNT(1) FROM orders "
                + "WHERE companion_id = ? AND status IN (0,1,2,5) "
                + "AND start_time < ? "
                + "AND DATE_ADD(start_time, INTERVAL duration_min MINUTE) > ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, companionId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void insert(Connection conn, Order o) throws SQLException {
        String sql = "INSERT INTO orders (order_no, user_id, companion_id, service_id, amount, platform_fee, "
                + "start_time, duration_min, status, remark) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOrderNo());
            ps.setLong(2, o.getUserId());
            ps.setLong(3, o.getCompanionId());
            ps.setLong(4, o.getServiceId());
            ps.setBigDecimal(5, o.getAmount());
            ps.setBigDecimal(6, o.getPlatformFee() != null ? o.getPlatformFee() : new BigDecimal("2.00"));
            ps.setTimestamp(7, Timestamp.valueOf(o.getStartTime()));
            ps.setInt(8, o.getDurationMin());
            ps.setInt(9, o.getStatus() != null ? o.getStatus() : 0);
            ps.setString(10, o.getRemark());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) o.setId(k.getLong(1));
            }
        }
    }

    public Order findById(Connection conn, long id) throws SQLException {
        String sql = "SELECT o.*, u2.nickname AS companion_nickname, "
                + "s.service_type, s.game "
                + "FROM orders o "
                + "JOIN companion c ON c.id = o.companion_id "
                + "JOIN sys_user u2 ON u2.id = c.user_id "
                + "JOIN game_service s ON s.id = o.service_id "
                + "WHERE o.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 按订单号查询：下单成功后跳转详情页使用（详情页也支持 id 方式）。 */
    public Order findByOrderNo(Connection conn, String orderNo) throws SQLException {
        String sql = "SELECT o.*, u2.nickname AS companion_nickname, "
                + "s.service_type, s.game "
                + "FROM orders o "
                + "JOIN companion c ON c.id = o.companion_id "
                + "JOIN sys_user u2 ON u2.id = c.user_id "
                + "JOIN game_service s ON s.id = o.service_id "
                + "WHERE o.order_no = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 条件更新：只有当前状态 = fromStatus 时才更新。返回受影响行数。 */
    public int updateStatus(Connection conn, long id, int fromStatus, int toStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ?, "
                + "finish_time = IF(? = 3, NOW(), finish_time), "
                + "update_time = NOW() "
                + "WHERE id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, toStatus);
            ps.setInt(2, toStatus);
            ps.setLong(3, id);
            ps.setInt(4, fromStatus);
            return ps.executeUpdate();
        }
    }

    /** 条件更新（玩家取消用：不依赖 from，只允许待接单 / 已接单取消）。 */
    public int cancel(Connection conn, long id, long userId) throws SQLException {
        String sql = "UPDATE orders SET status = 4, update_time = NOW() "
                + "WHERE id = ? AND user_id = ? AND status IN (0,1)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            return ps.executeUpdate();
        }
    }

    public int countByUser(Connection conn, long userId, Integer status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(1) FROM orders WHERE user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        if (status != null) { sql.append(" AND status = ?"); params.add(status); }
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Order> listByUser(Connection conn, long userId, Integer status,
                                  int page, int size) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT o.*, u2.nickname AS companion_nickname, s.service_type, s.game "
          + "FROM orders o "
          + "JOIN companion c ON c.id = o.companion_id "
          + "JOIN sys_user u2 ON u2.id = c.user_id "
          + "JOIN game_service s ON s.id = o.service_id "
          + "WHERE o.user_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        if (status != null) { sql.append("AND o.status = ? "); params.add(status); }
        sql.append("ORDER BY o.create_time DESC LIMIT ?, ?");
        params.add((page - 1) * size);
        params.add(size);

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    public List<Order> listForCompanion(Connection conn, long companionId, int page, int size) throws SQLException {
        String sql = "SELECT o.*, u.nickname AS companion_nickname, s.service_type, s.game "
                + "FROM orders o "
                + "JOIN game_service s ON s.id = o.service_id "
                + "JOIN companion c ON c.id = o.companion_id "
                + "JOIN sys_user u ON u.id = c.user_id "
                + "WHERE o.companion_id = ? "
                + "ORDER BY o.create_time DESC LIMIT ?, ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, companionId);
            ps.setInt(2, (page - 1) * size);
            ps.setInt(3, size);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNo(rs.getString("order_no"));
        o.setUserId(rs.getLong("user_id"));
        o.setCompanionId(rs.getLong("companion_id"));
        o.setServiceId(rs.getLong("service_id"));
        o.setAmount(rs.getBigDecimal("amount"));
        o.setPlatformFee(rs.getBigDecimal("platform_fee"));
        Timestamp st = rs.getTimestamp("start_time");
        o.setStartTime(st == null ? null : st.toLocalDateTime());
        o.setDurationMin(rs.getInt("duration_min"));
        o.setStatus(rs.getInt("status"));
        o.setRemark(rs.getString("remark"));
        Timestamp ft = rs.getTimestamp("finish_time");
        o.setFinishTime(ft == null ? null : ft.toLocalDateTime());
        Timestamp ct = rs.getTimestamp("create_time");
        o.setCreateTime(ct == null ? null : ct.toLocalDateTime());
        Timestamp ut = rs.getTimestamp("update_time");
        o.setUpdateTime(ut == null ? null : ut.toLocalDateTime());
        o.setCompanionNickname(rs.getString("companion_nickname"));
        o.setServiceType(rs.getString("service_type"));
        o.setGame(rs.getString("game"));
        return o;
    }
}
