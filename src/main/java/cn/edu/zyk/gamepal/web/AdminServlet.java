package cn.edu.zyk.gamepal.web;

import cn.edu.zyk.gamepal.common.PageResult;
import cn.edu.zyk.gamepal.dao.OrderDao;
import cn.edu.zyk.gamepal.entity.Order;
import cn.edu.zyk.gamepal.service.OrderService;
import cn.edu.zyk.gamepal.service.ReviewService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 管理员后台。路径加 /admin 前缀，由 RoleFilter 保护。 */
@WebServlet(name = "admin", urlPatterns = {"/admin/orders", "/admin/reviews", "/admin/stats"})
public class AdminServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.endsWith("/orders")) {
            listOrders(req, resp);
        } else {
            listOrders(req, resp);
        }
    }

    private void listOrders(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PageResult<Order> result = orderService.listByUser(0L, null, 1, 30);
        req.setAttribute("page", result);
        req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
    }
}
