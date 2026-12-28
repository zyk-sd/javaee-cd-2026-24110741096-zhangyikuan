<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/views/nav.jsp"/>
<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<title>评价 · GamePal</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head><body>
<div class="container">
    <h1 class="page-title">⭐ 评价订单 ${o.orderNo}</h1>

    <c:if test="${not empty error}">
        <div class="alert err">⚠️ ${error}</div>
    </c:if>

    <div class="card" style="color:#666;font-size:13px;">
        陪玩师：<strong>${o.companionNickname}</strong>　·　服务：${o.game} · ${o.serviceType}　·　金额：¥<c:out value="${o.amount}"/>
    </div>

    <form method="post" action="${pageContext.request.contextPath}/review/submit" class="card">
        <input type="hidden" name="orderId" value="${o.id}">

        <label>评分
            <div class="score-stars" style="margin-top:4px;" id="stars">
                <button type="button" data-v="1">★</button>
                <button type="button" data-v="2">★</button>
                <button type="button" data-v="3">★</button>
                <button type="button" data-v="4">★</button>
                <button type="button" data-v="5">★</button>
                <input type="hidden" name="score" id="scoreInput" value="${score > 0 ? score : 5}">
            </div>
        </label>

        <label>标签（可多选）
            <div class="tags">
                <c:set var="allTags" value="专业,沟通好,配合默契,节奏稳,人很友善,心态好,技术强"/>
                <c:forTokens var="t" items="${allTags}" delims=",">
                    <span class="tag" data-t="${t}">${t}</span>
                </c:forTokens>
                <input type="hidden" name="tags" id="tagsInput" value="${tags}">
            </div>
        </label>

        <label>评价内容（${score <= 2 ? '低分必须不少于 10 字' : '至少 10 字，最多 200 字'}）
            <textarea name="content" id="content" minlength="10" maxlength="200" required>${content}</textarea>
            <span style="color:#888;font-size:12px;" id="count"></span>
        </label>

        <label style="display:flex;align-items:center;gap:8px;">
            <input type="checkbox" name="anonymous" style="width:auto;"> 匿名评价
        </label>

        <button type="submit" class="btn-primary" style="width:auto;padding:10px 24px;">提交评价</button>
    </form>
</div>

<script>
(function(){
    var scoreBtn = document.querySelectorAll('#stars button');
    var scoreInput = document.getElementById('scoreInput');
    function paint(v){ scoreBtn.forEach(function(b){ b.classList.toggle('on', parseInt(b.dataset.v) <= v); }); }
    scoreBtn.forEach(function(b){ b.addEventListener('click', function(){ paint(parseInt(b.dataset.v)); scoreInput.value = b.dataset.v; }); });
    paint(parseInt(scoreInput.value));

    var tags = document.querySelectorAll('.tag');
    var tagsInput = document.getElementById('tagsInput');
    var selected = (tagsInput.value || '').split(',').filter(Boolean);
    tags.forEach(function(t){
        if (selected.indexOf(t.dataset.t) >= 0) t.classList.add('on');
        t.addEventListener('click', function(){
            var i = selected.indexOf(t.dataset.t);
            if (i >= 0) { selected.splice(i,1); t.classList.remove('on'); }
            else        { selected.push(t.dataset.t); t.classList.add('on'); }
            tagsInput.value = selected.join(',');
        });
    });

    var content = document.getElementById('content');
    var count = document.getElementById('count');
    function refreshCount(){ count.textContent = '已输入 ' + content.value.length + ' 字（限制 200）'; }
    content.addEventListener('input', refreshCount);
    refreshCount();
})();
</script>
</body></html>
