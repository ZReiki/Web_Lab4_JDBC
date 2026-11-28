<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Головна"/>
<c:set var="activePage" value="home"/>
<%@ include file="header.jspf" %>

<h1 class="h3 page-title mb-1">Вебсистема розподілу тем: довідники</h1>
<p class="text-muted mb-4">
    Лабораторна робота №4. CRUD-операції з таблицями викладачів, академічних груп і студентів
    та виконання запитів до бази даних <code>thesis_flow_lab4</code>.
</p>

<div class="row g-3 mb-4">
    <div class="col-md-4">
        <a class="card shadow-sm p-4 h-100 stat-card" href="${pageContext.request.contextPath}/teachers">
            <div class="text-muted small mb-1">Таблиця teachers</div>
            <div class="stat-number">${empty teachersCount ? '—' : teachersCount}</div>
            <div class="fw-semibold mt-2">Викладачі</div>
            <div class="text-muted small">Куратори академічних груп</div>
        </a>
    </div>
    <div class="col-md-4">
        <a class="card shadow-sm p-4 h-100 stat-card" href="${pageContext.request.contextPath}/groups">
            <div class="text-muted small mb-1">Таблиця academic_groups</div>
            <div class="stat-number">${empty groupsCount ? '—' : groupsCount}</div>
            <div class="fw-semibold mt-2">Групи</div>
            <div class="text-muted small">Кожна група має куратора-викладача</div>
        </a>
    </div>
    <div class="col-md-4">
        <a class="card shadow-sm p-4 h-100 stat-card" href="${pageContext.request.contextPath}/students">
            <div class="text-muted small mb-1">Таблиця students</div>
            <div class="stat-number">${empty studentsCount ? '—' : studentsCount}</div>
            <div class="fw-semibold mt-2">Студенти</div>
            <div class="text-muted small">Кожен студент належить до групи</div>
        </a>
    </div>
</div>

<div class="card shadow-sm p-4">
    <h2 class="h5 mb-2">Зв'язки між таблицями</h2>
    <p class="mb-2">
        <span class="badge badge-open">teachers</span> 1 : N
        <span class="badge badge-open">academic_groups</span> 1 : N
        <span class="badge badge-open">students</span>
    </p>
    <p class="text-muted small mb-3">
        Видалити викладача, який курує групу, або групу, у якій є студенти, не можна (обмеження ON DELETE RESTRICT).
    </p>
    <a href="${pageContext.request.contextPath}/queries" class="btn btn-brand align-self-start">Перейти до запитів</a>
</div>

<%@ include file="footer.jspf" %>
