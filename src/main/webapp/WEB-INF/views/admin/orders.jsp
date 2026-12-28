<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>后台管理 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">🛠️ 后台管理 · 订单</h1>
    <div class="card" style="padding:0;overflow:hidden;">
        <table>
            <thead><tr>
                <th>订单号</th><th>陪玩师</th><th>服务</th><th>金额</th>
                <th>状态</th><th>下单时间</th>
            </tr></thead>
            <tbody>
                <c:forEach var="o" items="${page.rows}">
                    <tr>
                        <td>${o.orderNo}</td>
                        <td>${o.companionNickname}</td>
                        <td>${o.serviceType}</td>
                        <td>¥<c:out value="${o.amount}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${o.status == 0}"><span class="badge wait">待接单</span></c:when>
                                <c:when test="${o.status == 3}"><span class="badge done">已完成</span></c:when>
                                <c:otherwise><span class="badge ok">进行中/其他</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>
</body></html>
