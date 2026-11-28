package ua.edu.nuos.web_lab4_jdbc.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.dao.GroupDao;
import ua.edu.nuos.web_lab4_jdbc.dao.StudentDao;
import ua.edu.nuos.web_lab4_jdbc.model.Student;
import ua.edu.nuos.web_lab4_jdbc.util.ErrorMessages;
import ua.edu.nuos.web_lab4_jdbc.util.Flash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.emptyToNull;
import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.required;

@WebServlet(name = "StudentServlet", value = "/students")
public class StudentServlet extends HttpServlet {
    private StudentDao studentDao;
    private GroupDao groupDao;

    @Override
    public void init() {
        DatabaseConfig config = new DatabaseConfig();
        studentDao = new StudentDao(config);
        groupDao = new GroupDao(config);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            // список груп потрібен для випадного списку у формі та для фільтра
            req.setAttribute("groups", groupDao.findAll());

            if ("find".equals(action)) {
                try {
                    long id = Long.parseLong(req.getParameter("id"));
                    Student student = studentDao.findById(id);

                    if (student != null) {
                        req.setAttribute("students", Collections.singletonList(student));
                    } else {
                        req.setAttribute("students", Collections.emptyList());
                        req.setAttribute("errorMessage", "Студента з ID " + id + " не знайдено!");
                    }
                } catch (NumberFormatException e) {
                    req.setAttribute("errorMessage", "Некоректний ID для пошуку!");
                    req.setAttribute("students", studentDao.findAll());
                }
            } else {
                if ("edit".equals(action)) {
                    try {
                        long id = Long.parseLong(req.getParameter("id"));
                        Student student = studentDao.findById(id);

                        if (student != null) {
                            req.setAttribute("student", student);
                        } else {
                            req.setAttribute("errorMessage", "Студента з ID " + id + " не знайдено!");
                        }
                    } catch (NumberFormatException e) {
                        req.setAttribute("errorMessage", "Некоректний ID!");
                    }
                }

                // фільтр за групою: якщо групу не вибрано, показуємо всіх студентів
                String groupIdParam = req.getParameter("groupId");
                if (groupIdParam != null && !groupIdParam.isBlank()) {
                    long groupId = Long.parseLong(groupIdParam);
                    req.setAttribute("selectedGroupId", groupId);
                    req.setAttribute("students", studentDao.findByGroup(groupId));
                } else {
                    req.setAttribute("students", studentDao.findAll());
                }
            }
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
            req.setAttribute("students", Collections.emptyList());
        } catch (NumberFormatException e) {
            req.setAttribute("errorMessage", "Некоректний ID групи для фільтра!");
            req.setAttribute("students", Collections.emptyList());
        }

        Flash.moveToRequest(req);
        req.getRequestDispatcher("/WEB-INF/views/students.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("save".equals(action)) {
                String studentIdParam = req.getParameter("studentId");
                boolean isNew = studentIdParam == null || studentIdParam.isBlank();

                Student student = new Student();
                if (!isNew) {
                    student.setStudentId(Long.parseLong(studentIdParam));
                }
                student.setGroupId(Long.parseLong(required(req.getParameter("groupId"), "Група")));
                student.setLastName(required(req.getParameter("lastName"), "Прізвище"));
                student.setFirstName(required(req.getParameter("firstName"), "Ім'я"));
                student.setMiddleName(emptyToNull(req.getParameter("middleName")));
                student.setEmail(required(req.getParameter("email"), "Email"));
                student.setStudentCardNo(emptyToNull(req.getParameter("studentCardNo")));
                student.setHeadman(req.getParameter("headman") != null);

                if (isNew) {
                    studentDao.create(student);
                    Flash.success(req, "Студента " + student.getFullName() + " успішно додано!");
                } else if (studentDao.findById(student.getStudentId()) == null) {
                    Flash.error(req, "Студента для редагування не знайдено!");
                } else {
                    studentDao.update(student);
                    Flash.success(req, "Дані студента успішно оновлено!");
                }

            } else if ("delete".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                Student student = studentDao.findById(id);
                if (student != null) {
                    studentDao.delete(id);
                    Flash.success(req, "Студента " + student.getFullName() + " успішно видалено!");
                } else {
                    Flash.error(req, "Студента з ID " + id + " не знайдено!");
                }
            }
        } catch (SQLException e) {
            Flash.error(req, ErrorMessages.fromSql(e));
        } catch (IllegalArgumentException e) {
            Flash.error(req, e instanceof NumberFormatException ? "Некоректне числове значення!" : e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/students");
    }
}
