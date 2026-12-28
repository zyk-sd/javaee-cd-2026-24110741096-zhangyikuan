package cn.edu.zyk.gamepal.web;

import cn.edu.zyk.gamepal.entity.Order;
import cn.edu.zyk.gamepal.entity.Review;
import cn.edu.zyk.gamepal.entity.User;
import cn.edu.zyk.gamepal.service.OrderService;
import cn.edu.zyk.gamepal.service.ReviewService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "review", urlPatterns = {"/review/submit", "/review/view"})
public class ReviewServlet extends HttpServlet {

    private final ReviewService reviewService = new ReviewService();
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.endsWith("/view")) {
            showView(req, resp);
        } else {
            // 进入评价页（待评价订单 → 评价表单）
            showForm(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("loginUser");
        long orderId = CompanionServlet.parseInt(req.getParameter("orderId"), -1);
        int score = CompanionServlet.parseInt(req.getParameter("score"), 0);
        String content = req.getParameter("content");
        String tags = req.getParameter("tags");
        boolean anon = "on".equalsIgnoreCase(req.getParameter("anonymous"));

        try {
            reviewService.submit(u.getId(), orderId, score, content, tags, anon);
            resp.sendRedirect(req.getContextPath() + "/review/view?orderId=" + orderId);
        } catch (Exception e) {
            Order o = orderService.findById(orderId);
            req.setAttribute("error", e.getMessage());
            req.setAttribute("o", o);
            req.setAttribute("orderId", orderId);
            req.setAttribute("score", score);
            req.setAttribute("content", content);
            req.setAttribute("tags", tags);
            req.getRequestDispatcher("/WEB-INF/views/review/submit.jsp").forward(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long orderId = CompanionServlet.parseInt(req.getParameter("orderId"), -1);
        if (orderId <= 0) { resp.sendError(400); return; }
        Order o = orderService.findById(orderId);
        if (o == null || o.getStatus() != Order.FINISHED) {
            resp.sendError(400, "只有已完成订单可以评价");
            return;
        }
        Review existing = reviewService.findByOrderId(orderId);
        if (existing != null) {
            resp.sendRedirect(req.getContextPath() + "/review/view?orderId=" + orderId);
            return;
        }
        req.setAttribute("o", o);
        req.setAttribute("orderId", orderId);
        req.getRequestDispatcher("/WEB-INF/views/review/submit.jsp").forward(req, resp);
    }

    private void showView(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long orderId = CompanionServlet.parseInt(req.getParameter("orderId"), -1);
        if (orderId <= 0) { resp.sendError(400); return; }
        Review r = reviewService.findByOrderId(orderId);
        req.setAttribute("r", r);
        req.setAttribute("orderId", orderId);
        req.getRequestDispatcher("/WEB-INF/views/review/view.jsp").forward(req, resp);
    }
}
