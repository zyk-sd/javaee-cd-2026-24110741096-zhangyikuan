<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 · GamePal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="login-body">
<div class="login-wrap">
    <div class="login-brand">
        <h1>🎮 GamePal</h1>
        <p class="slogan">游戏陪玩订单与评价系统</p>
        <ul class="tips">
            <li>玩家可以挑选陪玩师下单、评价服务</li>
            <li>陪玩师展示段位、接单、完成对局</li>
            <li>管理员审核陪玩师、处理订单纠纷</li>
        </ul>
    </div>
    <div class="login-form">
        <h2>登录</h2>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert err">⚠️ ${error}</div>
        <% } %>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <input type="hidden" name="from" value="${param.from}">
            <label>账号
                <input type="text" name="username" required value="${param.username}"
                       placeholder="admin / player_zyk / beicheng">
            </label>
            <label>密码
                <input type="password" name="password" required placeholder="admin123 / 12345678 / abc12345">
            </label>
            <button type="submit" class="btn-primary">登录</button>
        </form>
        <div class="demo">
            <p>演示账号：</p>
            <p>管理员 <code>admin / admin123</code></p>
            <p>玩家   <code>player_zyk / 12345678</code></p>
            <p>陪玩师 <code>beicheng / abc12345</code></p>
        </div>
    </div>
</div>
</body>
</html>
