package cn.edu.zyk.gamepal.web;

import cn.edu.zyk.gamepal.common.PageResult;
import cn.edu.zyk.gamepal.entity.Companion;
import cn.edu.zyk.gamepal.entity.GameService;
import cn.edu.zyk.gamepal.service.CompanionService;
import cn.edu.zyk.gamepal.service.ReviewService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "companion", urlPatterns = {"/companion", "/companion/detail"})
public class CompanionServlet extends HttpServlet {

    private final CompanionService companionService = new CompanionService();
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.endsWith("/detail")) {
            showDetail(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String game = trimToNull(req.getParameter("game"));
        String keyword = trimToNull(req.getParameter("keyword"));
        String sort = trimToNull(req.getParameter("sort"));
        int page = parseInt(req.getParameter("page"), 1);
        PageResult<Companion> result = companionService.search(game, keyword, sort, page, 6);

        List<String> games = java.util.Arrays.asList("王者荣耀", "英雄联盟", "无畏契约", "CS2");
        req.setAttribute("page", result);
        req.setAttribute("game", game);
        req.setAttribute("keyword", keyword);
        req.setAttribute("sort", sort);
        req.setAttribute("games", games);
        req.getRequestDispatcher("/WEB-INF/views/companion/list.jsp").forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = parseInt(req.getParameter("id"), -1);
        if (id <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "缺少陪玩师 id");
            return;
        }
        Companion c = companionService.findById(id);
        if (c == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "陪玩师不存在");
            return;
        }
        List<GameService> services = companionService.listServicesByGame(c.getGame());
        var reviews = reviewService.listByCompanion(id);
        int[] dist = reviewService.countByScore(id);

        req.setAttribute("c", c);
        req.setAttribute("services", services);
        req.setAttribute("reviews", reviews);
        req.setAttribute("scoreDist", dist);
        req.getRequestDispatcher("/WEB-INF/views/companion/detail.jsp").forward(req, resp);
    }

    static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    static int parseInt(String s, int def) {
        try { return s == null || s.isEmpty() ? def : Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return def; }
    }
}
