package cn.edu.zyk.gamepal.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

@WebServlet(name = "hello", urlPatterns = "/hello", loadOnStartup = 1)
public class HelloServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(HelloServlet.class.getName());

    @Override
    public void init() throws ServletException {
        LOG.info("[Lifecycle] HelloServlet.init()");
    }

    @Override
    public void destroy() {
        LOG.info("[Lifecycle] HelloServlet.destroy()");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) name = "同学";
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset=\"UTF-8\"><title>GamePal Hello</title>");
        out.println("<link rel=stylesheet href=\"" + req.getContextPath() + "/static/css/style.css\">");
        out.println("</head><body class=hello>");
        out.println("<h3>你好，" + name + "！欢迎来到 GamePal 🎮</h3>");
        out.println("<p>当前服务器时间：" + now + "</p>");
        out.println("<p>上下文：<code>" + req.getContextPath() + "</code> · 实例哈希：<code>" + this.hashCode() + "</code></p>");
        out.println("<p>技术栈：Java EE 8（javax.servlet 4.0.1）+ Tomcat 9</p>");
        out.println("<p><a href=\"" + req.getContextPath() + "/login\">→ 进入登录页</a></p>");
        out.println("</body></html>");
        out.flush();
    }
}
