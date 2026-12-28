<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>${c.nickname} · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <div class="card detail-head">
        <span class="avatar-big">${fn:substring(c.nickname,0,1)}</span>
        <div>
            <h2>${c.nickname}</h2>
            <div class="meta">${c.game} · ${c.rankLevel} · ¥<c:out value="${c.pricePerRound}"/>/局</div>
            <div class="stars" style="margin-top:6px;">
                ★ <c:out value="${c.rating}"/>　·　${c.reviewCount} 条评价　·　已接 ${c.orderCount} 单
            </div>
            <p style="color:#666;margin-top:12px;max-width:540px;"><c:out value="${c.intro}"/></p>
        </div>
    </div>

    <%-- 服务选择 & 下单入口 --%>
    <div class="card">
        <h3 style="margin-top:0;">可预约的服务</h3>
        <c:choose>
            <c:when test="${empty services}">
                <p style="color:#888;">暂无可预约服务</p>
            </c:when>
            <c:otherwise>
                <div class="cards" style="grid-template-columns:repeat(auto-fill,minmax(240px,1fr));">
                    <c:forEach var="s" items="${services}">
                        <a class="card-companion" href="${pageContext.request.contextPath}/order/create?companionId=${c.id}&serviceId=${s.id}">
                            <strong>${s.serviceType}</strong>
                            <p style="margin:4px 0;color:#888;font-size:12px;">${s.description != null ? s.description : '时长 '}${s.durationMin} 分钟</p>
                            <p style="color:#ff7a3c;font-weight:700;">¥<c:out value="${s.price}"/></p>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <%-- 评价区 --%>
    <div class="card">
        <h3 style="margin-top:0;">玩家评价</h3>
        <c:if test="${c.reviewCount > 0}">
            <c:forEach begin="5" end="1" step="-1" var="i">
                <div style="display:flex;align-items:center;gap:10px;margin:4px 0;font-size:13px;">
                    <span style="width:28px;">${i}星</span>
                    <div style="flex:1;background:#eef0f4;border-radius:4px;height:8px;">
                        <div style="background:#ff9f1c;height:100%;width:${scoreDist[i-1]/c.reviewCount*100}%;border-radius:4px;"></div>
                    </div>
                    <span style="color:#888;width:30px;text-align:right;">${scoreDist[i-1]}</span>
                </div>
            </c:forEach>
        </c:if>

        <ul class="timeline" style="list-style:none;margin-top:18px;padding-left:0;">
            <c:choose>
                <c:when test="${empty reviews}">
                    <li style="color:#888;">暂无评价</li>
                </c:when>
                <c:otherwise>
                    <c:forEach var="r" items="${reviews}">
                        <li style="padding:12px 0;border-bottom:1px dashed #eef0f4;list-style:none;">
                            <strong>${r.anonymous == 1 ? '匿名玩家' : (r.userNickname != null ? r.userNickname : '玩家')}</strong>
                            <span class="stars" style="margin-left:10px;">
                                <c:forEach begin="1" end="${r.score}">★</c:forEach>
                                <c:forEach begin="${r.score+1}" end="5">☆</c:forEach>
                            </span>
                            <p style="margin:6px 0;color:#444;"><c:out value="${r.content}"/></p>
                            <c:if test="${r.tags != null}">
                                <c:forTokens var="t" items="${r.tags}" delims=",">
                                    <span style="display:inline-block;padding:2px 8px;background:#eef4ff;color:#3a6cff;border-radius:10px;font-size:12px;margin-right:4px;">${t}</span>
                                </c:forTokens>
                            </c:if>
                        </li>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </ul>
    </div>
</div>
</body></html>
