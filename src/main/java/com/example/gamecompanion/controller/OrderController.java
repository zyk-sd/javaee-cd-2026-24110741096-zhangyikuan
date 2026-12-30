package com.example.gamecompanion.controller;

import com.example.gamecompanion.model.GameOrder;
import com.example.gamecompanion.model.OrderStatus;
import com.example.gamecompanion.model.Role;
import com.example.gamecompanion.model.User;
import com.example.gamecompanion.service.GameOrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 订单中心控制器：只负责接收参数、组装 Model 与返回视图名。
 * 订单的可见范围、状态机与金额计算全部下沉到 {@link GameOrderService}，
 * 避免 Controller 直接调用 Repository 造成分层穿透。
 */
@Controller
@Validated
public class OrderController {

    private final GameOrderService orderService;

    public OrderController(GameOrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 订单列表：按角色过滤 + 按状态筛选。
     * 管理员看全部；玩家看自己的；陪玩师看分配给自己的。
     */
    @GetMapping("/orders")
    public String list(@RequestParam(value = "status", required = false) String status,
                       HttpSession session, Model model) {
        User me = (User) session.getAttribute("loginUser");

        List<GameOrder> orders = orderService.visibleOrders(me, status);
        OrderStatus filter = orderService.parseStatus(status);

        model.addAttribute("active", "orders");
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("currentStatus", filter == null ? "" : filter.name());
        model.addAttribute("reviewedMap", orderService.reviewedMap(orders));
        model.addAttribute("settledMap", orderService.settledMap(orders));
        model.addAttribute("isPlayer", me.getRole() == Role.PLAYER);
        model.addAttribute("isAdmin", me.getRole() == Role.ADMIN);
        // 下单可选的在陪玩账号（只显示在线且已绑定账号的）
        model.addAttribute("onlineCompanions", orderService.onlineCompanions());
        return "orders";
    }

    /** 玩家下单：时长由 JSR-380 与 Service 双重校验 */
    @PostMapping("/orders/create")
    public String create(@RequestParam("companionId") Long companionId,
                         @RequestParam("hours") @Min(1) @Max(12) Integer hours,
                         @RequestParam(value = "remark", required = false) String remark,
                         HttpSession session,
                         RedirectAttributes ra) {
        User me = (User) session.getAttribute("loginUser");
        try {
            GameOrder order = orderService.create(me, companionId, hours, remark);
            ra.addFlashAttribute("msg", "下单成功，订单号 " + order.getOrderNo() + "，等待陪玩接单");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    /** 接单：陪玩师本人或管理员 */
    @PostMapping("/orders/accept/{id}")
    public String accept(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User me = (User) session.getAttribute("loginUser");
        try {
            GameOrder order = orderService.accept(id, me);
            ra.addFlashAttribute("msg", "接单成功，订单 " + order.getOrderNo() + " 进入服务中");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    /** 完成服务：陪玩师本人或管理员 */
    @PostMapping("/orders/complete/{id}")
    public String complete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User me = (User) session.getAttribute("loginUser");
        try {
            GameOrder order = orderService.complete(id, me);
            ra.addFlashAttribute("msg", "订单 " + order.getOrderNo() + " 已完成，玩家现在可以评价了");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    /** 取消订单：下单玩家本人或管理员，仅限待接单状态 */
    @PostMapping("/orders/cancel/{id}")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User me = (User) session.getAttribute("loginUser");
        try {
            GameOrder order = orderService.cancel(id, me);
            ra.addFlashAttribute("msg", "订单 " + order.getOrderNo() + " 已取消");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }
}
