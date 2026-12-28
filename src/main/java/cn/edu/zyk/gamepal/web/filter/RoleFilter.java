package cn.edu.zyk.gamepal.web.filter;

import cn.edu.zyk.gamepal.entity.User;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 管理员权限过滤器：role != 9 时返回 403。 */
public class RoleFilter implements Filter {

    @Override public void init(FilterConfig f) {}
    @Override public void destroy() {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null || !user.isAdmin()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<!DOCTYPE html><html><head><meta charset=UTF-8>"
                    + "<title>403</title></head><body style=text-align:center;padding-top:100px>"
                    + "<h2>403 · 无权访问</h2>"
                    + "<p>只有管理员可以进入后台。</p>"
                    + "<a href=\"" + request.getContextPath() + "/companion\">返回首页</a>"
                    + "</body></html>");
            return;
        }
        chain.doFilter(req, resp);
    }
}
