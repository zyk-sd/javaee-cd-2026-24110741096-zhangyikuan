package com.example.gamecompanion.service;

import com.example.gamecompanion.model.Companion;
import com.example.gamecompanion.model.GameOrder;
import com.example.gamecompanion.model.OrderStatus;
import com.example.gamecompanion.model.Role;
import com.example.gamecompanion.model.Settlement;
import com.example.gamecompanion.model.User;
import com.example.gamecompanion.repository.CompanionRepository;
import com.example.gamecompanion.repository.GameOrderRepository;
import com.example.gamecompanion.repository.ReviewRepository;
import com.example.gamecompanion.repository.SettlementRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 服务层单元测试（JUnit 5 + Mockito，不启动 Spring 上下文）。
 * 覆盖两类高风险场景：金额抽成计算、订单状态机非法迁移。
 */
class ServiceLayerTest {

    private GameOrder orderOf(String amount, OrderStatus status) {
        GameOrder order = new GameOrder();
        order.setId(1L);
        order.setOrderNo("GP202612300001");
        order.setAmount(new BigDecimal(amount));
        order.setStatus(status);
        order.setCompanion(new Companion());
        return order;
    }

    @Test
    @DisplayName("结算抽成 10%：136.00 → 抽成 13.60，陪玩收入 122.40")
    void settleCommissionIsTenPercent() {
        SettlementRepository settlementRepository = mock(SettlementRepository.class);
        GameOrderRepository orderRepository = mock(GameOrderRepository.class);
        SettlementService service = new SettlementService(settlementRepository, orderRepository);

        GameOrder order = orderOf("136.00", OrderStatus.COMPLETED);
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
        when(settlementRepository.findByOrderId(1L)).thenReturn(Optional.empty());
        when(settlementRepository.save(any(Settlement.class))).thenAnswer(inv -> inv.getArgument(0));

        Settlement settlement = service.settle(order);

        assertEquals(new BigDecimal("136.00"), settlement.getGrossAmount());
        assertEquals(new BigDecimal("13.60"), settlement.getCommission());
        assertEquals(new BigDecimal("122.40"), settlement.getNetAmount());
        verify(orderRepository).findByIdForUpdate(1L);
    }

    @Test
    @DisplayName("结算幂等：同一订单重复结算返回原单据，不再插入新记录")
    void settleIsIdempotent() {
        SettlementRepository settlementRepository = mock(SettlementRepository.class);
        GameOrderRepository orderRepository = mock(GameOrderRepository.class);
        SettlementService service = new SettlementService(settlementRepository, orderRepository);

        GameOrder order = orderOf("100.00", OrderStatus.COMPLETED);
        Settlement existing = new Settlement();
        existing.setId(9L);
        existing.setGrossAmount(new BigDecimal("100.00"));

        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
        when(settlementRepository.findByOrderId(1L)).thenReturn(Optional.of(existing));

        Settlement result = service.settle(order);

        assertEquals(9L, result.getId());
        verify(settlementRepository, never()).save(any(Settlement.class));
    }

    @Test
    @DisplayName("状态机：已完成订单不能再次接单")
    void acceptRejectsNonPendingOrder() {
        GameOrderRepository orderRepository = mock(GameOrderRepository.class);
        CompanionRepository companionRepository = mock(CompanionRepository.class);
        GameOrderService service = new GameOrderService(
                orderRepository, companionRepository, mock(ReviewRepository.class), mock(SettlementRepository.class));

        GameOrder order = orderOf("90.00", OrderStatus.COMPLETED);
        User admin = new User("admin", "123456", "平台管理员", Role.ADMIN, "13800000001");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.accept(1L, admin));
        assertEquals("当前订单状态不是“待接单”，无法接单", ex.getMessage());

        verify(orderRepository, never()).save(any(GameOrder.class));
    }
}
