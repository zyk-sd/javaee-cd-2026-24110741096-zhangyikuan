<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>评价结果 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container" style="max-width:640px;">
    <h1 class="page-title">✅ 评价提交成功</h1>
    <c:if test="${r != null}">
    <div class="card">
        <div class="stars" style="font-size:22px;color:#ff9f1c;">
            <c:forEach begin="1" end="${r.score}">★</c:forEach>
            <c:forEach begin="${r.score+1}" end="5">☆</c:forEach>
            <span style="color:#222;font-size:14px;margin-left:10px;">${r.score} 星</span>
        </div>
        <p style="margin:12px 0;color:#444;"><c:out value="${r.content}"/></p>
        <c:if test="${r.tags != null}">
            <c:forTokens var="t" items="${r.tags}" delims=",">
                <span style="display:inline-block;padding:2px 8px;background:#eef4ff;color:#3a6cff;border-radius:10px;font-size:12px;margin-right:4px;">${t}</span>
            </c:forTokens>
        </c:if>
        <div style="color:#888;font-size:12px;margin-top:14px;">
            评价时间：<fmt:formatDate value="${r.createTime}" pattern="yyyy-MM-dd HH:mm"/>
            <c:if test="${r.reply != null}">
                <br>陪玩师回复：<c:out value="${r.reply}"/>
            </c:if>
        </div>
    </div>
    </c:if>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/order/my">回到我的订单</a>
</div>
</body></html>
