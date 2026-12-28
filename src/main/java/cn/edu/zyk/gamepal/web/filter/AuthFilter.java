package cn.edu.zyk.gamepal.web.filter;

import cn.edu.zyk.gamepal.entity.User;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** 登录过滤器：未登录重定向 /login?from=原地址。 */
public class AuthFilter implements Filter {

    private static final Set<String> WHITE_LIST = new HashSet<>(Arrays.asList(
            "/login", "/logout", "/hello", "/health", "/error", "/404", "/500",
            "/login.jsp", "/WEB-INF", "/favicon.ico", "/",
            "/companion", "/review", "/order/detail", "/admin"
    ));

    @Override public void init(FilterConfig f) {}
    @Override public void destroy() {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String ctx = request.getContextPath();
        String uri = request.getRequestURI().substring(ctx.length());

        // 放行静态资源
        if (uri.startsWith("/static/") || uri.startsWith("/WEB-INF/")) {
            chain.doFilter(req, resp);
            return;
        }
        // 放行白名单
        String path = uri.split("\\?")[0];
        if (WHITE_LIST.contains(path)) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                    || "application/json".equalsIgnoreCase(request.getContentType())) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"登录已失效\"}");
            } else {
                String from = path.isEmpty() ? "/" : path;
                response.sendRedirect(ctx + "/login?from=" + URLEncoder.encode(from, StandardCharsets.UTF_8.name()));
            }
            return;
        }
        chain.doFilter(req, resp);
    }
}
