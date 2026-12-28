<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>下单 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">✍️ 确认订单</h1>

    <c:if test="${not empty error}">
        <div class="alert err">⚠️ ${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/order/submit" class="card">
        <input type="hidden" name="companionId" value="${param.companionId}">
        <input type="hidden" name="serviceId" value="${param.serviceId}">

        <div class="form-row">
            <label>预约时间
                <input type="datetime-local" name="startTime" required value="${param.startTime}">
            </label>
            <label>备注（可选）
                <input type="text" name="remark" value="${param.remark}" placeholder="比如：我今天手感不太好，麻烦多带带我">
            </label>
        </div>

        <p style="color:#888;font-size:12px;margin-top:16px;">
            下单金额由服务端计算（含 ¥2 平台服务费），前端传值仅供展示。
        </p>
        <button type="submit" class="btn-primary" style="width:auto;padding:10px 24px;">提交订单</button>
    </form>
</div>
</body></html>
