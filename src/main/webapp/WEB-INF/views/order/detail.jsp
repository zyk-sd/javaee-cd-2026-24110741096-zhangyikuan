<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>订单详情 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">📋 订单 ${o.orderNo}</h1>

    <c:if test="${not empty param.err}">
        <div class="alert err"><c:out value="${param.err}"/></div>
    </c:if>

    <div class="card">
        <table>
            <tr><th>陪玩师</th><td>${o.companionNickname}</td><th>服务</th><td>${o.game} · ${o.serviceType}</td></tr>
            <tr><th>预约时间</th><td><fmt:formatDate value="${o.startTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <th>时长</th><td>${o.durationMin} 分钟</td></tr>
            <tr><th>金额</th><td colspan="3">
                服务价 ¥<c:out value="${o.amount}"/> （含平台服务费 ¥<c:out value="${o.platformFee}"/>）
            </td></tr>
            <tr><th>备注</th><td colspan="3">${o.remark != null ? o.remark : '—'}</td></tr>
            <tr><th>状态</th><td colspan="3">
                <c:choose>
                    <c:when test="${o.status == 0}"><span class="badge wait">待接单</span></c:when>
                    <c:when test="${o.status == 1}"><span class="badge ok">已接单</span></c:when>
                    <c:when test="${o.status == 2}"><span class="badge wait">进行中</span></c:when>
                    <c:when test="${o.status == 3}"><span class="badge done">已完成</span></c:when>
                    <c:when test="${o.status == 4}"><span class="badge cancel">已取消</span></c:when>
                    <c:otherwise><span class="badge wait">售后</span></c:otherwise>
                </c:choose>
            </td></tr>
        </table>
    </div>

    <div class="card">
        <h3 style="margin-top:0;">状态时间线</h3>
        <ol class="timeline">
            <li class="done">下单 · <fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm"/></li>
            <li class="<c:if test='${o.status >= 1}'>done</c:if>">陪玩师接单</li>
            <li class="<c:if test='${o.status >= 2}'>done</c:if>">服务开始</li>
            <li class="<c:if test='${o.status >= 3}'>done</c:if>">服务完成
                <c:if test="${o.finishTime != null}"> · <fmt:formatDate value="${o.finishTime}" pattern="HH:mm"/></c:if>
            </li>
            <li class="<c:if test='${o.status >= 3}'>done</c:if>">评价</li>
        </ol>
    </div>

    <div class="card">
        <h3 style="margin-top:0;">操作</h3>
        <div class="btn-group">
            <c:set var="ctx" value="${pageContext.request.contextPath}"/>
            <c:if test="${o.status == 3}">
                <a class="btn btn-primary" href="${ctx}/review/submit?orderId=${o.id}">去评价</a>
            </c:if>
            <c:if test="${o.status == 0 || o.status == 1}">
                <form method="post" action="${ctx}/order/action" style="display:inline;" onsubmit="return confirm('确认取消订单？')">
                    <input type="hidden" name="id" value="${o.id}">
                    <input type="hidden" name="op" value="cancel">
                    <button type="submit" class="btn btn-danger">取消订单</button>
                </form>
            </c:if>
            <a class="btn btn-ghost" href="${ctx}/order/my">返回我的订单</a>
        </div>
    </div>
</div>
</body></html>
