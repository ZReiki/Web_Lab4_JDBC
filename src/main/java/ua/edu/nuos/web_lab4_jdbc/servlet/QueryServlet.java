package ua.edu.nuos.web_lab4_jdbc.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.dao.GroupDao;
import ua.edu.nuos.web_lab4_jdbc.dao.StudentDao;
import ua.edu.nuos.web_lab4_jdbc.dao.TeacherDao;
import ua.edu.nuos.web_lab4_jdbc.util.ErrorMessages;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.required;

@WebServlet(name = "QueryServlet", value = "/queries")
public class QueryServlet extends HttpServlet {
    // назви запитів для випадного списку на сторінці
    private static final Map<Integer, String> QUERY_TITLES = new LinkedHashMap<>();

    static {
        QUERY_TITLES.put(1, "1. Студенти вибраної групи");
        QUERY_TITLES.put(2, "2. Групи, які курує викладач");
        QUERY_TITLES.put(3, "3. Статистика по групах (кількість студентів, староста)");
        QUERY_TITLES.put(4, "4. Пошук студентів за частиною прізвища");
        QUERY_TITLES.put(5, "5. Викладачі, які не курують жодної групи");
        QUERY_TITLES.put(6, "6. Групи вибраного року вступу");
    }

    private TeacherDao teacherDao;
    private GroupDao groupDao;
    private StudentDao studentDao;

    @Override
    public void init() {
        DatabaseConfig config = new DatabaseConfig();
        teacherDao = new TeacherDao(config);
        groupDao = new GroupDao(config);
        studentDao = new StudentDao(config);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        showPage(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int q = Integer.parseInt(req.getParameter("query"));
            req.setAttribute("q", q);
            req.setAttribute("queryTitle", QUERY_TITLES.get(q));

            switch (q) {
                case 1 -> {
                    long groupId = Long.parseLong(required(req.getParameter("groupId"), "Група"));
                    setResult(req, "students", studentDao.findByGroup(groupId), StudentDao.SQL_BY_GROUP);
                }
                case 2 -> {
                    long teacherId = Long.parseLong(required(req.getParameter("teacherId"), "Викладач"));
                    setResult(req, "groups", groupDao.findByCurator(teacherId), GroupDao.SQL_BY_CURATOR);
                }
                case 3 -> setResult(req, "stats", groupDao.getStatistics(), GroupDao.SQL_STATISTICS);
                case 4 -> {
                    String part = required(req.getParameter("lastNamePart"), "Частина прізвища");
                    setResult(req, "students", studentDao.searchByLastName(part), StudentDao.SQL_SEARCH_BY_LAST_NAME);
                }
                case 5 -> setResult(req, "teachers", teacherDao.findWithoutGroups(), TeacherDao.SQL_WITHOUT_GROUPS);
                case 6 -> {
                    int year = Integer.parseInt(required(req.getParameter("year"), "Рік вступу"));
                    setResult(req, "stats", groupDao.getStatisticsByYear(year), GroupDao.SQL_STATISTICS_BY_YEAR);
                }
                default -> req.setAttribute("errorMessage", "Невідомий запит!");
            }
        } catch (NumberFormatException e) {
            req.setAttribute("errorMessage", "Перевірте параметри запиту!");
        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
        }

        showPage(req, resp);
    }

    // кладе результат запиту і його SQL-текст у запит, щоб показати їх на сторінці
    private void setResult(HttpServletRequest req, String name, List<?> result, String sql) {
        req.setAttribute(name, result);
        req.setAttribute("resultCount", result.size());
        req.setAttribute("sql", sql);
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("queryTitles", QUERY_TITLES);
        try {
            // списки для параметрів запитів 1 і 2
            req.setAttribute("allGroups", groupDao.findAll());
            req.setAttribute("allTeachers", teacherDao.findAll());
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
        }
        req.getRequestDispatcher("/WEB-INF/views/queries.jsp").forward(req, resp);
    }
}
