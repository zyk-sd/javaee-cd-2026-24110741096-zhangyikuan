package cn.edu.zyk.gamepal.service;

import cn.edu.zyk.gamepal.common.DBUtil;
import cn.edu.zyk.gamepal.dao.CompanionDao;
import cn.edu.zyk.gamepal.dao.OrderDao;
import cn.edu.zyk.gamepal.dao.ReviewDao;
import cn.edu.zyk.gamepal.entity.Order;
import cn.edu.zyk.gamepal.entity.Review;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** 评价服务：提交（含同事务内评分聚合）+ 查询。 */
public class ReviewService {

    private final ReviewDao reviewDao = new ReviewDao();
    private final OrderDao orderDao = new OrderDao();
    private final CompanionDao companionDao = new CompanionDao();

    public void submit(long userId, long orderId, int score, String content,
                       String tags, boolean anonymous) {
        // 基础校验
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("评分必须在 1—5 星之间");
        }
        String text = content == null ? "" : content.trim();
        if (text.length() > 200) {
            throw new IllegalArgumentException("评价内容不能超过 200 字");
        }
        if (!text.isEmpty() && text.length() < 10) {
            throw new IllegalArgumentException("评价内容至少 10 个字，请再具体一些");
        }
        if (score <= 2 && text.length() < 10) {
            throw new IllegalArgumentException("评分低于 3 星时，请填写不少于 10 字的原因");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Order o = orderDao.findById(conn, orderId);
            if (o == null) throw new IllegalArgumentException("订单不存在");
            if (o.getUserId() != userId) throw new IllegalArgumentException("无权评价该订单");
            if (o.getStatus() != Order.FINISHED) {
                throw new IllegalArgumentException("只有已完成的订单可以评价");
            }
            try {
                reviewDao.insert(conn, orderId, userId, o.getCompanionId(),
                        score, text.isEmpty() ? null : text, tags, anonymous ? 1 : 0);
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new IllegalArgumentException("该订单已评价，不能重复提交");
            }
            // 同事务内聚合评分
            companionDao.refreshRating(conn, o.getCompanionId());
            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("评价提交失败", e);
        } catch (RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            resetAndClose(conn);
        }
    }

    public Review findByOrderId(long orderId) {
        try (Connection conn = DBUtil.getConnection()) {
            return reviewDao.findByOrderId(conn, orderId);
        } catch (SQLException e) {
            throw new RuntimeException("查询评价失败", e);
        }
    }

    public List<Review> listByCompanion(long companionId) {
        try (Connection conn = DBUtil.getConnection()) {
            return reviewDao.listByCompanion(conn, companionId);
        } catch (SQLException e) {
            throw new RuntimeException("查询评价失败", e);
        }
    }

    public int[] countByScore(long companionId) {
        try (Connection conn = DBUtil.getConnection()) {
            return reviewDao.countByScore(conn, companionId);
        } catch (SQLException e) {
            throw new RuntimeException("查询评分分布失败", e);
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) { try { conn.rollback(); } catch (SQLException ignored) {} }
    }
    private static void resetAndClose(Connection conn) {
        if (conn != null) {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
