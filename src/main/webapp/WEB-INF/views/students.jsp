<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Студенти"/>
<c:set var="activePage" value="students"/>
<%@ include file="header.jspf" %>

<h1 class="h3 page-title mb-1">Студенти</h1>
<p class="text-muted">Кожен студент належить до однієї академічної групи.</p>

<!-- Пошук за ID та фільтр за групою -->
<div class="card shadow-sm p-3 mb-4">
    <div class="row g-3">
        <form method="get" action="${pageContext.request.contextPath}/students" class="col-lg-6 row g-2 align-items-end">
            <input type="hidden" name="action" value="find">
            <div class="col-sm-6">
                <label for="findId" class="form-label">Пошук за ID</label>
                <input type="number" id="findId" name="id" min="1" class="form-control" required value="<c:out value='${param.id}'/>">
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-brand">Знайти</button>
            </div>
        </form>
        <form method="get" action="${pageContext.request.contextPath}/students" class="col-lg-6 row g-2 align-items-end">
            <div class="col-sm-6">
                <label for="filterGroup" class="form-label">Фільтр за групою</label>
                <select id="filterGroup" name="groupId" class="form-select">
                    <option value="">усі групи</option>
                    <c:forEach var="g" items="${groups}">
                        <option value="${g.groupId}" ${g.groupId == selectedGroupId ? 'selected' : ''}><c:out value="${g.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-brand">Показати</button>
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary">Скинути</a>
            </div>
        </form>
    </div>
</div>

<!-- Додавання/редагування запису -->
<div class="card shadow-sm p-4 mb-4 ${not empty student ? 'form-card-edit' : ''}">
    <h2 class="h5 mb-3">
        <c:choose>
            <c:when test="${not empty student}">Редагування студента (ID ${student.studentId})</c:when>
            <c:otherwise>Новий студент</c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${empty groups}">
        <p class="text-muted small">Спочатку створіть хоча б одну групу в розділі «Групи».</p>
    </c:if>
    <!-- група, яку підставляємо у форму: група студента при редагуванні або вибрана у фільтрі -->
    <c:set var="formGroupId" value="${not empty student ? student.groupId : selectedGroupId}"/>
    <form method="post" action="${pageContext.request.contextPath}/students">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="studentId" value="${student.studentId}">

        <div class="row g-3">
            <div class="col-md-4">
                <label for="lastName" class="form-label">Прізвище *</label>
                <input type="text" id="lastName" name="lastName" class="form-control" required maxlength="100"
                       value="<c:out value='${student.lastName}'/>">
            </div>
            <div class="col-md-4">
                <label for="firstName" class="form-label">Ім'я *</label>
                <input type="text" id="firstName" name="firstName" class="form-control" required maxlength="100"
                       value="<c:out value='${student.firstName}'/>">
            </div>
            <div class="col-md-4">
                <label for="middleName" class="form-label">По батькові</label>
                <input type="text" id="middleName" name="middleName" class="form-control" maxlength="100"
                       value="<c:out value='${student.middleName}'/>">
            </div>
            <div class="col-md-4">
                <label for="email" class="form-label">Email *</label>
                <input type="email" id="email" name="email" class="form-control" required maxlength="150"
                       placeholder="name@stud.nuos.edu.ua" value="<c:out value='${student.email}'/>">
            </div>
            <div class="col-md-3">
                <label for="studentCardNo" class="form-label">Студентський квиток</label>
                <input type="text" id="studentCardNo" name="studentCardNo" class="form-control" maxlength="32"
                       placeholder="КВ12345678" value="<c:out value='${student.studentCardNo}'/>">
            </div>
            <div class="col-md-3">
                <label for="groupId" class="form-label">Група *</label>
                <select id="groupId" name="groupId" class="form-select" required>
                    <option value="">— оберіть групу —</option>
                    <c:forEach var="g" items="${groups}">
                        <option value="${g.groupId}" ${g.groupId == formGroupId ? 'selected' : ''}><c:out value="${g.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2 d-flex align-items-end">
                <div class="form-check mb-2">
                    <input type="checkbox" id="headman" name="headman" class="form-check-input" ${student.headman ? 'checked' : ''}>
                    <label for="headman" class="form-check-label">Староста</label>
                </div>
            </div>
        </div>

        <div class="mt-3 d-flex gap-2">
            <button type="submit" class="btn btn-brand">${not empty student ? 'Зберегти зміни' : 'Додати'}</button>
            <c:if test="${not empty student}">
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary">Скасувати</a>
            </c:if>
        </div>
    </form>
</div>

<!-- Таблиця записів -->
<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr><th>ID</th><th>ПІБ</th><th>Група</th><th>Email</th><th>Квиток</th><th>Статус</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="s" items="${students}">
                <tr>
                    <td>${s.studentId}</td>
                    <td class="fw-semibold"><c:out value="${s.fullName}"/></td>
                    <td><c:out value="${s.groupName}"/></td>
                    <td><c:out value="${s.email}"/></td>
                    <td><c:out value="${empty s.studentCardNo ? '—' : s.studentCardNo}"/></td>
                    <td>
                        <c:if test="${s.headman}"><span class="badge badge-open">староста</span></c:if>
                        <c:if test="${not s.headman}"><span class="badge bg-secondary">студент</span></c:if>
                    </td>
                    <td class="text-end text-nowrap">
                        <a href="${pageContext.request.contextPath}/students?action=edit&id=${s.studentId}"
                           class="btn btn-outline-secondary btn-sm">Редагувати</a>
                        <form method="post" action="${pageContext.request.contextPath}/students" class="d-inline"
                              data-confirm="Видалити студента <c:out value='${s.fullName}'/>?">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${s.studentId}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Видалити</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty students}">
                <tr><td colspan="7" class="text-muted">Студентів не знайдено</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="footer.jspf" %>
