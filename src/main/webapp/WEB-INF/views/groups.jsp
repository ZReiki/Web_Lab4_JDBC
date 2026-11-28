<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Групи"/>
<c:set var="activePage" value="groups"/>
<%@ include file="header.jspf" %>

<h1 class="h3 page-title mb-1">Академічні групи</h1>
<p class="text-muted">Кожній групі призначається куратор із таблиці викладачів.</p>

<!-- Пошук запису за ID -->
<div class="card shadow-sm p-3 mb-4">
    <form method="get" action="${pageContext.request.contextPath}/groups" class="row g-2 align-items-end">
        <input type="hidden" name="action" value="find">
        <div class="col-sm-4 col-md-3">
            <label for="findId" class="form-label">Пошук за ID</label>
            <input type="number" id="findId" name="id" min="1" class="form-control" required value="<c:out value='${param.id}'/>">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-brand">Знайти</button>
            <a href="${pageContext.request.contextPath}/groups" class="btn btn-outline-secondary">Показати всі</a>
        </div>
    </form>
</div>

<!-- Додавання/редагування запису -->
<div class="card shadow-sm p-4 mb-4 ${not empty group ? 'form-card-edit' : ''}">
    <h2 class="h5 mb-3">
        <c:choose>
            <c:when test="${not empty group}">Редагування групи (ID ${group.groupId})</c:when>
            <c:otherwise>Нова група</c:otherwise>
        </c:choose>
    </h2>
    <form method="post" action="${pageContext.request.contextPath}/groups">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="groupId" value="${group.groupId}">

        <div class="row g-3">
            <div class="col-md-2">
                <label for="name" class="form-label">Шифр *</label>
                <input type="text" id="name" name="name" class="form-control" required maxlength="32"
                       placeholder="4141" value="<c:out value='${group.name}'/>">
            </div>
            <div class="col-md-2">
                <label for="admissionYear" class="form-label">Рік вступу *</label>
                <input type="number" id="admissionYear" name="admissionYear" class="form-control" required
                       min="2000" max="2100" value="${group.admissionYear}">
            </div>
            <div class="col-md-4">
                <label for="specialtyCode" class="form-label">Спеціальність</label>
                <input type="text" id="specialtyCode" name="specialtyCode" class="form-control" maxlength="100"
                       placeholder="122 Комп'ютерні науки" value="<c:out value='${group.specialtyCode}'/>">
            </div>
            <div class="col-md-4">
                <label for="curatorTeacherId" class="form-label">Куратор *</label>
                <select id="curatorTeacherId" name="curatorTeacherId" class="form-select" required>
                    <option value="">— оберіть викладача —</option>
                    <c:forEach var="t" items="${teachers}">
                        <option value="${t.teacherId}" ${t.teacherId == group.curatorTeacherId ? 'selected' : ''}>
                            <c:out value="${t.fullName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-12">
                <label for="departmentName" class="form-label">Кафедра</label>
                <input type="text" id="departmentName" name="departmentName" class="form-control" maxlength="150"
                       value="<c:out value='${group.departmentName}'/>">
            </div>
        </div>

        <div class="mt-3 d-flex gap-2">
            <button type="submit" class="btn btn-brand">${not empty group ? 'Зберегти зміни' : 'Додати'}</button>
            <c:if test="${not empty group}">
                <a href="${pageContext.request.contextPath}/groups" class="btn btn-outline-secondary">Скасувати</a>
            </c:if>
        </div>
    </form>
</div>

<!-- Таблиця записів -->
<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr><th>ID</th><th>Група</th><th>Рік вступу</th><th>Спеціальність</th><th>Кафедра</th><th>Куратор</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="g" items="${groups}">
                <tr>
                    <td>${g.groupId}</td>
                    <td class="fw-semibold"><c:out value="${g.name}"/></td>
                    <td>${g.admissionYear}</td>
                    <td><c:out value="${empty g.specialtyCode ? '—' : g.specialtyCode}"/></td>
                    <td class="small"><c:out value="${empty g.departmentName ? '—' : g.departmentName}"/></td>
                    <td><c:out value="${g.curatorName}"/></td>
                    <td class="text-end text-nowrap">
                        <a href="${pageContext.request.contextPath}/students?groupId=${g.groupId}"
                           class="btn btn-brand btn-sm">Студенти</a>
                        <a href="${pageContext.request.contextPath}/groups?action=edit&id=${g.groupId}"
                           class="btn btn-outline-secondary btn-sm">Редагувати</a>
                        <form method="post" action="${pageContext.request.contextPath}/groups" class="d-inline"
                              data-confirm="Видалити групу <c:out value='${g.name}'/>?">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${g.groupId}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Видалити</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty groups}">
                <tr><td colspan="7" class="text-muted">Груп не знайдено</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="footer.jspf" %>
