package cn.edu.zyk.gamepal.dao;

import cn.edu.zyk.gamepal.entity.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 用户 DAO：查询 + 登录 + 更新。 */
public class UserDao {

    public User findByUsername(Connection conn, String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt, nickname, phone, role, status, fail_count, locked_until, create_time "
                + "FROM sys_user WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public User findById(Connection conn, long id) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt, nickname, phone, role, status, fail_count, locked_until, create_time "
                + "FROM sys_user WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void updateFailCountAndLock(Connection conn, long id, int failCount,
                                       java.sql.Timestamp lockedUntil) throws SQLException {
        String sql = "UPDATE sys_user SET fail_count = ?, locked_until = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, failCount);
            ps.setTimestamp(2, lockedUntil);
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    public void resetFailCount(Connection conn, long id) throws SQLException {
        String sql = "UPDATE sys_user SET fail_count = 0, locked_until = NULL WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setSalt(rs.getString("salt"));
        u.setNickname(rs.getString("nickname"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getInt("role"));
        u.setStatus(rs.getInt("status"));
        u.setFailCount(rs.getInt("fail_count"));
        java.sql.Timestamp lt = rs.getTimestamp("locked_until");
        u.setLockedUntil(lt == null ? null : lt.toLocalDateTime());
        u.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return u;
    }
}
