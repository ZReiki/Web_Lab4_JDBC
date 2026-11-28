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

// головна сторінка з кількістю записів у кожній таблиці
@WebServlet(name = "HomeServlet", urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {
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
        try {
            req.setAttribute("teachersCount", teacherDao.count());
            req.setAttribute("groupsCount", groupDao.count());
            req.setAttribute("studentsCount", studentDao.count());
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
        }
        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }
}
