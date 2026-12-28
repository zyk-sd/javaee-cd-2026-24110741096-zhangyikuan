package cn.edu.zyk.gamepal.service;

import cn.edu.zyk.gamepal.common.DBUtil;
import cn.edu.zyk.gamepal.common.OrderNoGenerator;
import cn.edu.zyk.gamepal.common.PageResult;
import cn.edu.zyk.gamepal.dao.CompanionDao;
import cn.edu.zyk.gamepal.dao.OrderDao;
import cn.edu.zyk.gamepal.dao.ReviewDao;
import cn.edu.zyk.gamepal.dao.ServiceDao;
import cn.edu.zyk.gamepal.entity.GameService;
import cn.edu.zyk.gamepal.entity.Order;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.util.List;

/** 订单服务：下单、状态流转、取消。 */
public class OrderService {

    private final OrderDao orderDao = new OrderDao();
    private final CompanionDao companionDao = new CompanionDao();
    private final ServiceDao serviceDao = new ServiceDao();
    private final ReviewDao reviewDao = new ReviewDao();

    /** 下单（事务内完成行锁、冲突检测、金额计算与写入）。 */
    public String placeOrder(long userId, long companionId, long serviceId,
                             LocalDateTime startTime, String remark) {
        LocalDateTime now = LocalDateTime.now();
        if (startTime == null || startTime.isBefore(now.plusMinutes(10))) {
            throw new IllegalArgumentException("请至少提前 10 分钟预约");
        }
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 行锁陪玩师，防止并发下单
            var c = companionDao.findByIdForUpdate(conn, companionId);
            if (c == null || c.getAuditStatus() == null || c.getAuditStatus() != 1) {
                throw new IllegalArgumentException("该陪玩师当前不可接单");
            }
            GameService s = serviceDao.findById(conn, serviceId);
            if (s == null || s.getStatus() == null || s.getStatus() != 1) {
                throw new IllegalArgumentException("服务项目已下架");
            }
            LocalDateTime end = startTime.plusMinutes(s.getDurationMin());
            if (orderDao.countConflict(conn, companionId, startTime, end) > 0) {
                throw new IllegalArgumentException("该时段陪玩师已有订单，请更换时间");
            }

            BigDecimal platformFee = new BigDecimal("2.00");
            BigDecimal amount = s.getPrice().add(platformFee);

            Order o = new Order();
            o.setOrderNo(OrderNoGenerator.next());
            o.setUserId(userId);
            o.setCompanionId(companionId);
            o.setServiceId(serviceId);
            o.setAmount(amount);
            o.setPlatformFee(platformFee);
            o.setStartTime(startTime);
            o.setDurationMin(s.getDurationMin());
            o.setStatus(Order.PENDING);
            o.setRemark(remark);
            try {
                orderDao.insert(conn, o);
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new IllegalStateException("订单号重复，请重试");
            }
            conn.commit();
            return o.getOrderNo();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("下单失败", e);
        } catch (RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            resetAndClose(conn);
        }
    }

    /** 条件更新：只有当前状态 = from 时才流转到 to。 */
    public void transit(long orderId, int from, int to) {
        try (Connection conn = DBUtil.getConnection()) {
            int rows = orderDao.updateStatus(conn, orderId, from, to);
            if (rows != 1) {
                throw new IllegalStateException("订单状态已变化，请刷新后重试");
            }
        } catch (SQLException e) {
            throw new RuntimeException("更新订单失败", e);
        }
    }

    /** 玩家取消（允许待接单/已接单）。 */
    public void cancel(long orderId, long userId) {
        try (Connection conn = DBUtil.getConnection()) {
            int rows = orderDao.cancel(conn, orderId, userId);
            if (rows != 1) {
                Order o = orderDao.findById(conn, orderId);
                if (o == null) throw new IllegalArgumentException("订单不存在");
                if (o.getUserId() != userId) throw new IllegalStateException("无权取消该订单");
                throw new IllegalStateException("订单已进入后续流程，无法取消");
            }
        } catch (SQLException e) {
            throw new RuntimeException("取消订单失败", e);
        }
    }

    public Order findById(long id) {
        try (Connection conn = DBUtil.getConnection()) {
            return orderDao.findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    /** 按订单号查询（下单成功后的跳转使用）。 */
    public Order findByOrderNo(String orderNo) {
        try (Connection conn = DBUtil.getConnection()) {
            return orderDao.findByOrderNo(conn, orderNo);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    public PageResult<Order> listByUser(long userId, Integer status, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1 || size > 30) size = 8;
        try (Connection conn = DBUtil.getConnection()) {
            List<Order> rows = orderDao.listByUser(conn, userId, status, page, size);
            int total = orderDao.countByUser(conn, userId, status);
            return new PageResult<>(rows, total, page, size);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    public List<Order> listForCompanion(long companionId, int page, int size) {
        try (Connection conn = DBUtil.getConnection()) {
            return orderDao.listForCompanion(conn, companionId, page, size);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try { conn.rollback(); } catch (SQLException ignored) {}
        }
    }

    private static void resetAndClose(Connection conn) {
        if (conn != null) {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
