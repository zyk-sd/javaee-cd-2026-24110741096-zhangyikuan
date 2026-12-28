<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>陪玩师列表 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">🧑‍🎤 陪玩师</h1>

    <form class="filter" method="get">
        <select name="game">
            <option value="">全部游戏</option>
            <c:forEach var="g" items="${games}">
                <option value="${g}" ${game eq g ? 'selected' : ''}>${g}</option>
            </c:forEach>
        </select>
        <input type="text" name="keyword" value="${keyword}" placeholder="昵称 / 游戏 / 介绍">
        <select name="sort">
            <option value="" ${sort eq '' or sort eq null ? 'selected' : ''}>默认（评分优先）</option>
            <option value="price" ${sort eq 'price' ? 'selected' : ''}>价格低 → 高</option>
        </select>
        <button type="submit">筛选</button>
    </form>

    <c:choose>
        <c:when test="${empty page.rows}">
            <div class="card" style="text-align:center;padding:40px;color:#888;">
                没有符合条件的陪玩师
            </div>
        </c:when>
        <c:otherwise>
            <div class="cards">
                <c:forEach var="c" items="${page.rows}">
                    <a class="card-companion" href="${pageContext.request.contextPath}/companion/detail?id=${c.id}">
                        <div class="head">
                            <span class="avatar">${fn:substring(c.nickname,0,1)}</span>
                            <div>
                                <strong>${c.nickname}</strong>
                                <p>${c.game} · ${c.rankLevel}</p>
                            </div>
                            <span class="price">¥<c:out value="${c.pricePerRound}"/>/局</span>
                        </div>
                        <p class="intro"><c:out value="${c.intro}"/></p>
                        <div class="foot">
                            <span>★ <c:out value="${c.rating}"/>（${c.reviewCount} 条评价）</span>
                            <span class="btn-primary" style="padding:4px 12px;font-size:12px;">立即预约</span>
                        </div>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <%-- 分页 --%>
    <c:if test="${page.totalPages > 1}">
        <div class="pager">
            <c:forEach begin="1" end="${page.totalPages}" var="p">
                <c:choose>
                    <c:when test="${p == page.page}">
                        <span class="current">${p}</span>
                    </c:when>
                    <c:otherwise>
                        <a href="?game=${game}&keyword=${keyword}&sort=${sort}&page=${p}">${p}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
        </div>
    </c:if>
</div>
</body></html>
