package cn.edu.zyk.gamepal.web;

import cn.edu.zyk.gamepal.common.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet(name = "health", urlPatterns = "/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        boolean dbUp;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1")) {
            try (ResultSet rs = ps.executeQuery()) { rs.next(); }
            dbUp = true;
        } catch (SQLException e) {
            dbUp = false;
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
        String body = "{\"status\":\"" + (dbUp ? "UP" : "DOWN")
                + "\",\"db\":\"" + (dbUp ? "UP" : "DOWN")
                + "\",\"version\":\"1.0.0\"}";
        PrintWriter w = resp.getWriter();
        w.write(body);
        w.flush();
    }
}
