<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="true"
           import="cn.edu.zyk.gamepal.entity.User" %>
<%
    User u = (User) session.getAttribute("loginUser");
    if (u == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    String ctx = request.getContextPath();
%>
<nav class="topnav">
    <a class="brand" href="<%=ctx%>/companion">🎮 GamePal 陪玩</a>
    <a href="<%=ctx%>/companion">陪玩师</a>
    <a href="<%=ctx%>/order/my">我的订单</a>
    <% if (u.isAdmin()) { %>
        <a href="<%=ctx%>/admin/orders">后台</a>
    <% } %>
    <span class="spacer"></span>
    <span class="user">👤 <%=u.getNickname()%>
        <% if (u.isPlayer()) { %>(玩家)<% }
           else if (u.isCompanionUser()) { %>(陪玩师)<% }
           else { %>(管理员)<% } %>
    </span>
    <a href="<%=ctx%>/logout">退出</a>
</nav>
