package cn.edu.zyk.gamepal.service;

import cn.edu.zyk.gamepal.common.DBUtil;
import cn.edu.zyk.gamepal.dao.UserDao;
import cn.edu.zyk.gamepal.entity.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/** 用户认证服务。密码 = SHA-256( salt + password )。 */
public class UserService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String plainPassword) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            User u = userDao.findByUsername(conn, username);
            if (u == null) return null;
            if (u.getStatus() != 1) {
                throw new IllegalStateException("账号已被冻结，请联系管理员");
            }
            // 锁定检查
            if (u.getFailCount() != null && u.getFailCount() >= 5
                    && u.getLockedUntil() != null
                    && u.getLockedUntil().isAfter(LocalDateTime.now())) {
                throw new IllegalStateException("账号已锁定，" + u.getLockedUntil().toString().substring(11) + " 后再试");
            }
            if (verify(u.getSalt(), plainPassword, u.getPasswordHash())) {
                userDao.resetFailCount(conn, u.getId());
                return u;
            }
            // 失败累加
            int nextFail = (u.getFailCount() == null ? 0 : u.getFailCount()) + 1;
            Timestamp lock = null;
            if (nextFail >= 5) {
                lock = Timestamp.valueOf(LocalDateTime.now().plusMinutes(10));
            }
            userDao.updateFailCountAndLock(conn, u.getId(), nextFail, lock);
            return null;
        }
    }

    static String hashPassword(String salt, String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + plain).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean verify(String salt, String plain, String expectedHash) {
        if (salt == null || plain == null || expectedHash == null) return false;
        return hashPassword(salt, plain).equalsIgnoreCase(expectedHash);
    }
}
