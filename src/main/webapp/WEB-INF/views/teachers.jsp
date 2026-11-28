<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Викладачі"/>
<c:set var="activePage" value="teachers"/>
<%@ include file="header.jspf" %>

<h1 class="h3 page-title mb-1">Викладачі</h1>
<p class="text-muted">Викладач стає куратором, коли його призначають у розділі «Групи».</p>

<!-- Пошук запису за ID -->
<div class="card shadow-sm p-3 mb-4">
    <form method="get" action="${pageContext.request.contextPath}/teachers" class="row g-2 align-items-end">
        <input type="hidden" name="action" value="find">
        <div class="col-sm-4 col-md-3">
            <label for="findId" class="form-label">Пошук за ID</label>
            <input type="number" id="findId" name="id" min="1" class="form-control" required value="<c:out value='${param.id}'/>">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-brand">Знайти</button>
            <a href="${pageContext.request.contextPath}/teachers" class="btn btn-outline-secondary">Показати всіх</a>
        </div>
    </form>
</div>

<!-- Додавання/редагування запису -->
<div class="card shadow-sm p-4 mb-4 ${not empty teacher ? 'form-card-edit' : ''}">
    <h2 class="h5 mb-3">
        <c:choose>
            <c:when test="${not empty teacher}">Редагування викладача (ID ${teacher.teacherId})</c:when>
            <c:otherwise>Новий викладач</c:otherwise>
        </c:choose>
    </h2>
    <form method="post" action="${pageContext.request.contextPath}/teachers">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="teacherId" value="${teacher.teacherId}">

        <div class="row g-3">
            <div class="col-md-4">
                <label for="lastName" class="form-label">Прізвище *</label>
                <input type="text" id="lastName" name="lastName" class="form-control" required maxlength="100"
                       value="<c:out value='${teacher.lastName}'/>">
            </div>
            <div class="col-md-4">
                <label for="firstName" class="form-label">Ім'я *</label>
                <input type="text" id="firstName" name="firstName" class="form-control" required maxlength="100"
                       value="<c:out value='${teacher.firstName}'/>">
            </div>
            <div class="col-md-4">
                <label for="middleName" class="form-label">По батькові</label>
                <input type="text" id="middleName" name="middleName" class="form-control" maxlength="100"
                       value="<c:out value='${teacher.middleName}'/>">
            </div>
            <div class="col-md-4">
                <label for="email" class="form-label">Email *</label>
                <input type="email" id="email" name="email" class="form-control" required maxlength="150"
                       placeholder="name@nuos.edu.ua" value="<c:out value='${teacher.email}'/>">
            </div>
            <div class="col-md-4">
                <label for="academicTitle" class="form-label">Посада / звання</label>
                <input type="text" id="academicTitle" name="academicTitle" class="form-control" maxlength="100"
                       placeholder="доцент" value="<c:out value='${teacher.academicTitle}'/>">
            </div>
            <div class="col-md-4">
                <label for="degree" class="form-label">Науковий ступінь</label>
                <input type="text" id="degree" name="degree" class="form-control" maxlength="100"
                       placeholder="к.т.н." value="<c:out value='${teacher.degree}'/>">
            </div>
        </div>

        <div class="mt-3 d-flex gap-2">
            <button type="submit" class="btn btn-brand">${not empty teacher ? 'Зберегти зміни' : 'Додати'}</button>
            <c:if test="${not empty teacher}">
                <a href="${pageContext.request.contextPath}/teachers" class="btn btn-outline-secondary">Скасувати</a>
            </c:if>
        </div>
    </form>
</div>

<!-- Таблиця записів -->
<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr><th>ID</th><th>ПІБ</th><th>Email</th><th>Посада</th><th>Ступінь</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="t" items="${teachers}">
                <tr>
                    <td>${t.teacherId}</td>
                    <td class="fw-semibold"><c:out value="${t.fullName}"/></td>
                    <td><c:out value="${t.email}"/></td>
                    <td><c:out value="${empty t.academicTitle ? '—' : t.academicTitle}"/></td>
                    <td><c:out value="${empty t.degree ? '—' : t.degree}"/></td>
                    <td class="text-end text-nowrap">
                        <a href="${pageContext.request.contextPath}/teachers?action=edit&id=${t.teacherId}"
                           class="btn btn-outline-secondary btn-sm">Редагувати</a>
                        <form method="post" action="${pageContext.request.contextPath}/teachers" class="d-inline"
                              data-confirm="Видалити викладача <c:out value='${t.fullName}'/>?">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${t.teacherId}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Видалити</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty teachers}">
                <tr><td colspan="6" class="text-muted">Викладачів не знайдено</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="footer.jspf" %>
