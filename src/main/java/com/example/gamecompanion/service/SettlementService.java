package com.example.gamecompanion.service;

import com.example.gamecompanion.model.GameOrder;
import com.example.gamecompanion.model.Settlement;
import com.example.gamecompanion.repository.GameOrderRepository;
import com.example.gamecompanion.repository.SettlementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 结算服务：封装“平台抽成 10%”的计算规则与结算入库逻辑。
 *
 * <p>并发控制：结算前用 {@code findByIdForUpdate} 对订单行加悲观写锁
 * （PESSIMISTIC_WRITE，对应 SQL 的 SELECT ... FOR UPDATE），
 * 保证同一订单被并发发起结算时只会生成一条结算单；已结算则直接返回原单据（幂等）。</p>
 */
@Service
public class SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);

    /** 平台抽成比例：10% */
    public static final BigDecimal COMMISSION_RATE = new BigDecimal("0.10");

    private final SettlementRepository settlementRepository;
    private final GameOrderRepository orderRepository;

    public SettlementService(SettlementRepository settlementRepository,
                             GameOrderRepository orderRepository) {
        this.settlementRepository = settlementRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * 为订单生成结算单（幂等）。
     * 金额规则：
     *   grossAmount（订单总额） = 订单金额
     *   commission（平台抽成）  = 订单金额 × 10%
     *   netAmount（陪玩收入）   = 订单金额 - 平台抽成
     */
    @Transactional
    public Settlement settle(GameOrder order) {
        // 1. 悲观写锁锁定订单行，串行化同一订单的并发结算
        GameOrder locked = orderRepository.findByIdForUpdate(order.getId())
                .orElseThrow(() -> new IllegalArgumentException("订单不存在，无法结算"));

        // 2. 幂等：已结算直接返回原单据，不重复生成
        Optional<Settlement> existing = settlementRepository.findByOrderId(locked.getId());
        if (existing.isPresent()) {
            log.info("结算幂等命中 orderId={} settlementId={}", locked.getId(), existing.get().getId());
            return existing.get();
        }

        // 3. 计算金额：BigDecimal + HALF_UP，避免浮点尾差
        BigDecimal gross = locked.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal commission = gross.multiply(COMMISSION_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(commission).setScale(2, RoundingMode.HALF_UP);

        Settlement settlement = new Settlement();
        settlement.setOrder(locked);
        settlement.setCompanion(locked.getCompanion());
        settlement.setGrossAmount(gross);
        settlement.setCommission(commission);
        settlement.setNetAmount(net);
        settlement.setSettleTime(LocalDateTime.now());
        Settlement saved = settlementRepository.save(settlement);

        log.info("结算完成 orderNo={} gross={} commission={} net={}",
                locked.getOrderNo(), gross, commission, net);
        return saved;
    }
}
