<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Запити"/>
<c:set var="activePage" value="queries"/>
<%@ include file="header.jspf" %>

<h1 class="h3 page-title mb-1">Запити до бази даних</h1>
<p class="text-muted">Оберіть запит, вкажіть параметри та натисніть «Виконати». Результат і текст SQL-запиту з'являться нижче.</p>

<!-- Вибір запиту та його параметрів -->
<div class="card shadow-sm p-4 mb-4">
    <form method="post" action="${pageContext.request.contextPath}/queries">
        <div class="row g-3 align-items-end">
            <div class="col-lg-6">
                <label for="query" class="form-label">Запит</label>
                <select id="query" name="query" class="form-select">
                    <c:forEach var="entry" items="${queryTitles}">
                        <option value="${entry.key}" ${param.query == entry.key.toString() ? 'selected' : ''}>${entry.value}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- атрибут data-q містить номери запитів, для яких потрібне поле -->
            <div class="col-lg-4 param" data-q="1">
                <label for="groupId" class="form-label">Група</label>
                <select id="groupId" name="groupId" class="form-select" required>
                    <c:forEach var="g" items="${allGroups}">
                        <option value="${g.groupId}" ${param.groupId == g.groupId.toString() ? 'selected' : ''}><c:out value="${g.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-lg-4 param" data-q="2">
                <label for="teacherId" class="form-label">Викладач</label>
                <select id="teacherId" name="teacherId" class="form-select" required>
                    <c:forEach var="t" items="${allTeachers}">
                        <option value="${t.teacherId}" ${param.teacherId == t.teacherId.toString() ? 'selected' : ''}><c:out value="${t.fullName}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-lg-4 param" data-q="4">
                <label for="lastNamePart" class="form-label">Частина прізвища</label>
                <input type="text" id="lastNamePart" name="lastNamePart" class="form-control" required maxlength="100"
                       placeholder="ко" value="<c:out value='${param.lastNamePart}'/>">
            </div>
            <div class="col-lg-4 param" data-q="6">
                <label for="year" class="form-label">Рік вступу</label>
                <input type="number" id="year" name="year" class="form-control" required min="2000" max="2100"
                       placeholder="2022" value="<c:out value='${param.year}'/>">
            </div>
            <div class="col-lg-4" id="noParams">
                <p class="text-muted small mb-2">Цей запит виконується без параметрів.</p>
            </div>

            <div class="col-lg-2">
                <button type="submit" class="btn btn-brand w-100">Виконати</button>
            </div>
        </div>
    </form>
</div>

<!-- Результат виконання запиту -->
<c:if test="${not empty sql}">
    <div class="card shadow-sm mb-3">
        <div class="card-header bg-white d-flex justify-content-between align-items-center flex-wrap gap-2">
            <h2 class="h6 mb-0">${queryTitle}</h2>
            <span class="badge badge-open">Знайдено записів: ${resultCount}</span>
        </div>
        <div class="card-body">
            <div class="text-muted small mb-1">SQL-запит (параметри передаються через PreparedStatement):</div>
            <pre class="sql-text"><c:out value="${sql}"/></pre>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <!-- запити 1 і 4: студенти -->
                <c:if test="${not empty students}">
                    <thead class="table-light">
                    <tr><th>ID</th><th>ПІБ</th><th>Група</th><th>Email</th><th>Квиток</th><th>Статус</th></tr>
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
                        </tr>
                    </c:forEach>
                    </tbody>
                </c:if>

                <!-- запит 2: групи викладача -->
                <c:if test="${not empty groups}">
                    <thead class="table-light">
                    <tr><th>ID</th><th>Група</th><th>Рік вступу</th><th>Спеціальність</th><th>Кафедра</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="g" items="${groups}">
                        <tr>
                            <td>${g.groupId}</td>
                            <td class="fw-semibold"><c:out value="${g.name}"/></td>
                            <td>${g.admissionYear}</td>
                            <td><c:out value="${empty g.specialtyCode ? '—' : g.specialtyCode}"/></td>
                            <td class="small"><c:out value="${empty g.departmentName ? '—' : g.departmentName}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </c:if>

                <!-- запити 3 і 6: статистика по групах -->
                <c:if test="${not empty stats}">
                    <thead class="table-light">
                    <tr><th>Група</th><th>Рік вступу</th><th>Куратор</th><th>Студентів</th><th>Староста</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="st" items="${stats}">
                        <tr>
                            <td class="fw-semibold"><c:out value="${st.groupName}"/></td>
                            <td>${st.admissionYear}</td>
                            <td><c:out value="${st.curator}"/></td>
                            <td>${st.studentsCount}</td>
                            <td>
                                <c:if test="${not empty st.headman}"><c:out value="${st.headman}"/></c:if>
                                <c:if test="${empty st.headman}"><span class="badge badge-pending">не обрано</span></c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </c:if>

                <!-- запит 5: викладачі без груп -->
                <c:if test="${not empty teachers}">
                    <thead class="table-light">
                    <tr><th>ID</th><th>ПІБ</th><th>Email</th><th>Посада</th><th>Ступінь</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="t" items="${teachers}">
                        <tr>
                            <td>${t.teacherId}</td>
                            <td class="fw-semibold"><c:out value="${t.fullName}"/></td>
                            <td><c:out value="${t.email}"/></td>
                            <td><c:out value="${empty t.academicTitle ? '—' : t.academicTitle}"/></td>
                            <td><c:out value="${empty t.degree ? '—' : t.degree}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </c:if>

                <c:if test="${resultCount == 0}">
                    <tbody><tr><td class="text-muted">За цим запитом записів не знайдено</td></tr></tbody>
                </c:if>
            </table>
        </div>
    </div>
</c:if>

<script src="${pageContext.request.contextPath}/js/queries.js"></script>
<%@ include file="footer.jspf" %>
