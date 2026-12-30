package com.example.gamecompanion.service;

import com.example.gamecompanion.model.Companion;
import com.example.gamecompanion.model.GameOrder;
import com.example.gamecompanion.model.OrderStatus;
import com.example.gamecompanion.model.Role;
import com.example.gamecompanion.model.User;
import com.example.gamecompanion.repository.CompanionRepository;
import com.example.gamecompanion.repository.GameOrderRepository;
import com.example.gamecompanion.repository.ReviewRepository;
import com.example.gamecompanion.repository.SettlementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单领域服务：承接原来写在 Controller 里的订单查询、状态流转与校验逻辑。
 *
 * <p>分层约定：Controller 只负责取参数、塞 Model、返回视图名；
 * 订单的可见范围、状态机与金额计算全部收敛到这里，便于单测与复用。</p>
 *
 * <p>状态机：PENDING ──接单──▶ ACCEPTED ──完成──▶ COMPLETED
 * <br>　　　　PENDING ──取消──▶ CANCELLED（仅待接单可取消）</p>
 */
@Service
public class GameOrderService {

    private static final Logger log = LoggerFactory.getLogger(GameOrderService.class);

    /** 单笔订单允许的服务时长上下限（小时） */
    public static final int MIN_HOURS = 1;
    public static final int MAX_HOURS = 12;

    private final GameOrderRepository orderRepository;
    private final CompanionRepository companionRepository;
    private final ReviewRepository reviewRepository;
    private final SettlementRepository settlementRepository;

    public GameOrderService(GameOrderRepository orderRepository,
                            CompanionRepository companionRepository,
                            ReviewRepository reviewRepository,
                            SettlementRepository settlementRepository) {
        this.orderRepository = orderRepository;
        this.companionRepository = companionRepository;
        this.reviewRepository = reviewRepository;
        this.settlementRepository = settlementRepository;
    }

    // ==================== 查询 ====================

    /**
     * 按角色返回当前用户可见的订单，并按状态筛选。
     * 管理员看全部；玩家看自己的；陪玩师看分配给自己的陪玩账号的订单。
     *
     * @param status 状态筛选值，null 或非法值表示“全部”
     */
    public List<GameOrder> visibleOrders(User me, String status) {
        List<GameOrder> orders;
        if (me.getRole() == Role.ADMIN) {
            orders = orderRepository.findAllByOrderByCreateTimeDesc();
        } else if (me.getRole() == Role.PLAYER) {
            orders = orderRepository.findByPlayerIdOrderByCreateTimeDesc(me.getId());
        } else {
            Companion companion = companionRepository.findByUserId(me.getId()).orElse(null);
            orders = companion == null
                    ? List.of()
                    : orderRepository.findByCompanionIdOrderByCreateTimeDesc(companion.getId());
        }
        OrderStatus filter = parseStatus(status);
        if (filter == null) {
            return orders;
        }
        return orders.stream().filter(o -> o.getStatus() == filter).toList();
    }

    /** 解析状态筛选参数，非法值视为“全部” */
    public OrderStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** 每条订单是否已评价，供列表页决定按钮是否可用 */
    public Map<Long, Boolean> reviewedMap(List<GameOrder> orders) {
        Map<Long, Boolean> map = new HashMap<>();
        for (GameOrder order : orders) {
            map.put(order.getId(), reviewRepository.existsByOrderId(order.getId()));
        }
        return map;
    }

    /** 每条订单是否已结算，供列表页决定按钮是否可用 */
    public Map<Long, Boolean> settledMap(List<GameOrder> orders) {
        Map<Long, Boolean> map = new HashMap<>();
        for (GameOrder order : orders) {
            map.put(order.getId(), settlementRepository.existsByOrderId(order.getId()));
        }
        return map;
    }

    /** 下单可选的在陪玩账号（在线且已绑定登录账号） */
    public List<Companion> onlineCompanions() {
        return companionRepository.findByOnlineTrueOrderByIdAsc();
    }

    // ==================== 状态流转 ====================

    /**
     * 玩家下单：校验角色、时长、陪玩在线状态后生成订单。
     * 金额按“当时单价 × 时长”快照，避免陪玩后续改价影响历史订单。
     */
    @Transactional
    public GameOrder create(User me, Long companionId, Integer hours, String remark) {
        if (me.getRole() != Role.PLAYER) {
            throw new IllegalStateException("只有玩家可以下单");
        }
        if (hours == null || hours < MIN_HOURS || hours > MAX_HOURS) {
            throw new IllegalArgumentException("服务时长必须在 " + MIN_HOURS + "~" + MAX_HOURS + " 小时之间");
        }
        Companion companion = companionRepository.findById(companionId)
                .orElseThrow(() -> new IllegalArgumentException("陪玩账号不存在"));
        if (Boolean.FALSE.equals(companion.getOnline())) {
            throw new IllegalStateException("该陪玩当前不在线，暂时无法下单");
        }

        GameOrder order = new GameOrder();
        order.setOrderNo(generateOrderNo());
        order.setPlayer(me);
        order.setCompanion(companion);
        order.setHours(hours);
        order.setUnitPrice(companion.getPricePerHour());
        order.setAmount(companion.getPricePerHour()
                .multiply(BigDecimal.valueOf(hours))
                .setScale(2, RoundingMode.HALF_UP));
        order.setStatus(OrderStatus.PENDING);
        order.setRemark(remark);
        order.setCreateTime(LocalDateTime.now());
        GameOrder saved = orderRepository.save(order);

        log.info("订单创建 orderNo={} playerId={} companionId={} hours={} amount={}",
                saved.getOrderNo(), me.getId(), companionId, hours, saved.getAmount());
        return saved;
    }

    /** 接单：陪玩师本人或管理员，仅 PENDING → ACCEPTED */
    @Transactional
    public GameOrder accept(Long orderId, User me) {
        GameOrder order = requireOrder(orderId);
        if (!canServe(me, order)) {
            throw new IllegalStateException("只有该订单对应的陪玩师或管理员可以接单");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("当前订单状态不是“待接单”，无法接单");
        }
        OrderStatus from = order.getStatus();
        order.setStatus(OrderStatus.ACCEPTED);
        order.setAcceptTime(LocalDateTime.now());
        GameOrder saved = orderRepository.save(order);
        log.info("订单状态变更 orderNo={} {} -> {} operator={}",
                saved.getOrderNo(), from, saved.getStatus(), me.getUsername());
        return saved;
    }

    /** 完成服务：陪玩师本人或管理员，仅 ACCEPTED → COMPLETED */
    @Transactional
    public GameOrder complete(Long orderId, User me) {
        GameOrder order = requireOrder(orderId);
        if (!canServe(me, order)) {
            throw new IllegalStateException("只有该订单对应的陪玩师或管理员可以完成订单");
        }
        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("只有“服务中”的订单才能标记完成");
        }
        OrderStatus from = order.getStatus();
        order.setStatus(OrderStatus.COMPLETED);
        order.setFinishTime(LocalDateTime.now());
        GameOrder saved = orderRepository.save(order);
        log.info("订单状态变更 orderNo={} {} -> {} operator={}",
                saved.getOrderNo(), from, saved.getStatus(), me.getUsername());
        return saved;
    }

    /** 取消订单：下单玩家本人或管理员，仅 PENDING → CANCELLED */
    @Transactional
    public GameOrder cancel(Long orderId, User me) {
        GameOrder order = requireOrder(orderId);
        boolean isOwner = order.getPlayer().getId().equals(me.getId());
        if (!isOwner && me.getRole() != Role.ADMIN) {
            throw new IllegalStateException("只有下单玩家或管理员可以取消订单");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("只有“待接单”的订单可以取消");
        }
        OrderStatus from = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        GameOrder saved = orderRepository.save(order);
        log.info("订单状态变更 orderNo={} {} -> {} operator={}",
                saved.getOrderNo(), from, saved.getStatus(), me.getUsername());
        return saved;
    }

    // ==================== 内部工具 ====================

    private GameOrder requireOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
    }

    /** 判断当前用户是否可以操作该订单（接单 / 完成） */
    private boolean canServe(User me, GameOrder order) {
        if (me.getRole() == Role.ADMIN) {
            return true;
        }
        if (me.getRole() != Role.COMPANION) {
            return false;
        }
        User companionUser = order.getCompanion().getUser();
        return companionUser != null && companionUser.getId().equals(me.getId());
    }

    /** 生成订单号：GP + 时间 + 随机三位数字 */
    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "GP" + time + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }
}
