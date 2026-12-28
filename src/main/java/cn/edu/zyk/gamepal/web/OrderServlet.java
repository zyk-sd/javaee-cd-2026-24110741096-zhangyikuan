package cn.edu.zyk.gamepal.web;

import cn.edu.zyk.gamepal.common.PageResult;
import cn.edu.zyk.gamepal.entity.Order;
import cn.edu.zyk.gamepal.entity.User;
import cn.edu.zyk.gamepal.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 订单相关：/order/create、/order/submit、/order/detail、/order/my、/order/action?op=... */
@WebServlet(name = "order", urlPatterns = {"/order/create", "/order/submit",
        "/order/detail", "/order/my", "/order/action"})
public class OrderServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        String ctx = req.getContextPath();

        if (uri.endsWith("/create")) {
            req.getRequestDispatcher("/WEB-INF/views/order/create.jsp").forward(req, resp);
        } else if (uri.endsWith("/detail")) {
            showDetail(req, resp);
        } else if (uri.endsWith("/my")) {
            myOrders(req, resp);
        } else {
            resp.sendRedirect(ctx + "/companion");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.endsWith("/submit")) {
            submit(req, resp);
        } else if (uri.endsWith("/action")) {
            action(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 支持两种定位方式：?id=1（列表点入）与 ?orderNo=GP...（下单成功后跳转）
        Order o = null;
        long id = CompanionServlet.parseInt(req.getParameter("id"), -1);
        if (id > 0) {
            o = orderService.findById(id);
        } else {
            String orderNo = CompanionServlet.trimToNull(req.getParameter("orderNo"));
            if (orderNo == null) { resp.sendError(400, "缺少订单 id 或 orderNo"); return; }
            o = orderService.findByOrderNo(orderNo);
        }
        if (o == null) { resp.sendError(404, "订单不存在"); return; }
        req.setAttribute("o", o);
        req.getRequestDispatcher("/WEB-INF/views/order/detail.jsp").forward(req, resp);
    }

    private void myOrders(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("loginUser");
        Integer status = null;
        String s = CompanionServlet.trimToNull(req.getParameter("status"));
        if (s != null) {
            try { status = Integer.parseInt(s); } catch (Exception ignored) {}
        }
        int page = CompanionServlet.parseInt(req.getParameter("page"), 1);
        PageResult<Order> result = orderService.listByUser(u.getId(), status, page, 8);
        req.setAttribute("page", result);
        req.setAttribute("status", status);
        req.getRequestDispatcher("/WEB-INF/views/order/my.jsp").forward(req, resp);
    }

    private void submit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("loginUser");
        long companionId = CompanionServlet.parseInt(req.getParameter("companionId"), -1);
        long serviceId = CompanionServlet.parseInt(req.getParameter("serviceId"), -1);
        String startStr = CompanionServlet.trimToNull(req.getParameter("startTime"));
        String remark = req.getParameter("remark");
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime start = LocalDateTime.parse(startStr, fmt);
            String orderNo = orderService.placeOrder(u.getId(), companionId, serviceId, start, remark);
            resp.sendRedirect(req.getContextPath() + "/order/detail?orderNo=" + orderNo);
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("companionId", companionId);
            req.setAttribute("serviceId", serviceId);
            req.setAttribute("startTime", startStr);
            req.setAttribute("remark", remark);
            req.getRequestDispatcher("/WEB-INF/views/order/create.jsp").forward(req, resp);
        }
    }

    private void action(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = (User) req.getSession().getAttribute("loginUser");
        long id = CompanionServlet.parseInt(req.getParameter("id"), -1);
        String op = CompanionServlet.trimToNull(req.getParameter("op"));
        if (id <= 0 || op == null) { resp.sendError(400); return; }
        String err = null;
        try {
            switch (op) {
                case "accept":
                    orderService.transit(id, Order.PENDING, Order.ACCEPTED);
                    break;
                case "start":
                    orderService.transit(id, Order.ACCEPTED, Order.PLAYING);
                    break;
                case "finish":
                    orderService.transit(id, Order.PLAYING, Order.FINISHED);
                    break;
                case "cancel":
                    orderService.cancel(id, u.getId());
                    break;
                default:
                    resp.sendError(400);
                    return;
            }
        } catch (Exception e) {
            // 业务校验失败（如状态已变化、无权取消）不中断页面，回到详情页并用 err 参数提示原因
            err = e.getMessage();
        }
        String target = req.getContextPath() + "/order/detail?id=" + id;
        if (err != null && !err.isEmpty()) {
            target += "&err=" + java.net.URLEncoder.encode(err, java.nio.charset.StandardCharsets.UTF_8);
        }
        resp.sendRedirect(target);
    }
}
