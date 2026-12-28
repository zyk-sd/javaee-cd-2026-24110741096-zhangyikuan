<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>我的订单 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">📚 我的订单</h1>

    <form class="filter" method="get">
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>待接单</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>已接单</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>进行中</option>
            <option value="3" ${status == 3 ? 'selected' : ''}>已完成</option>
            <option value="4" ${status == 4 ? 'selected' : ''}>已取消</option>
        </select>
        <button type="submit">筛选</button>
    </form>

    <div class="card" style="padding:0;overflow:hidden;">
        <c:choose>
            <c:when test="${empty page.rows}">
                <div style="padding:40px;text-align:center;color:#888;">
                    暂无订单，去 <a href="${pageContext.request.contextPath}/companion">找陪玩师预约一局吧</a>
                </div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead><tr>
                        <th>订单号</th><th>陪玩师</th><th>服务</th><th>预约时间</th>
                        <th>金额</th><th>状态</th><th>操作</th>
                    </tr></thead>
                    <tbody>
                    <c:forEach var="o" items="${page.rows}">
                        <tr>
                            <td>${o.orderNo}</td>
                            <td>${o.companionNickname}</td>
                            <td>${o.serviceType}</td>
                            <td><fmt:formatDate value="${o.startTime}" pattern="MM-dd HH:mm"/></td>
                            <td>¥<c:out value="${o.amount}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${o.status == 0}"><span class="badge wait">待接单</span></c:when>
                                    <c:when test="${o.status == 1}"><span class="badge ok">已接单</span></c:when>
                                    <c:when test="${o.status == 2}"><span class="badge wait">进行中</span></c:when>
                                    <c:when test="${o.status == 3}"><span class="badge done">已完成</span></c:when>
                                    <c:when test="${o.status == 4}"><span class="badge cancel">已取消</span></c:when>
                                    <c:otherwise><span class="badge wait">售后</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td><a href="${pageContext.request.contextPath}/order/detail?id=${o.id}">查看</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

    <c:if test="${page.totalPages > 1}">
        <div class="pager">
            <c:forEach begin="1" end="${page.totalPages}" var="p">
                <c:choose>
                    <c:when test="${p == page.page}"><span class="current">${p}</span></c:when>
                    <c:otherwise>
                        <a href="?status=${status}&page=${p}">${p}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
        </div>
    </c:if>
</div>
</body></html>
