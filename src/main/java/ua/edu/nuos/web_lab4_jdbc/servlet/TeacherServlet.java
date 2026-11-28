package ua.edu.nuos.web_lab4_jdbc.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.dao.TeacherDao;
import ua.edu.nuos.web_lab4_jdbc.model.Teacher;
import ua.edu.nuos.web_lab4_jdbc.util.ErrorMessages;
import ua.edu.nuos.web_lab4_jdbc.util.Flash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.emptyToNull;
import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.required;

@WebServlet(name = "TeacherServlet", value = "/teachers")
public class TeacherServlet extends HttpServlet {
    private TeacherDao teacherDao;

    @Override
    public void init() {
        teacherDao = new TeacherDao(new DatabaseConfig());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("find".equals(action)) {
                try {
                    long id = Long.parseLong(req.getParameter("id"));
                    Teacher teacher = teacherDao.findById(id);

                    if (teacher != null) {
                        req.setAttribute("teachers", Collections.singletonList(teacher));
                    } else {
                        req.setAttribute("teachers", Collections.emptyList());
                        req.setAttribute("errorMessage", "Викладача з ID " + id + " не знайдено!");
                    }
                } catch (NumberFormatException e) {
                    req.setAttribute("errorMessage", "Некоректний ID для пошуку!");
                    req.setAttribute("teachers", teacherDao.findAll());
                }
            } else {
                if ("edit".equals(action)) {
                    try {
                        long id = Long.parseLong(req.getParameter("id"));
                        Teacher teacher = teacherDao.findById(id);

                        if (teacher != null) {
                            req.setAttribute("teacher", teacher);
                        } else {
                            req.setAttribute("errorMessage", "Викладача з ID " + id + " не знайдено!");
                        }
                    } catch (NumberFormatException e) {
                        req.setAttribute("errorMessage", "Некоректний ID!");
                    }
                }
                req.setAttribute("teachers", teacherDao.findAll());
            }
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
            req.setAttribute("teachers", Collections.emptyList());
        }

        Flash.moveToRequest(req);
        req.getRequestDispatcher("/WEB-INF/views/teachers.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("save".equals(action)) {
                String teacherIdParam = req.getParameter("teacherId");
                boolean isNew = teacherIdParam == null || teacherIdParam.isBlank();

                Teacher teacher = new Teacher();
                if (!isNew) {
                    teacher.setTeacherId(Long.parseLong(teacherIdParam));
                }
                teacher.setLastName(required(req.getParameter("lastName"), "Прізвище"));
                teacher.setFirstName(required(req.getParameter("firstName"), "Ім'я"));
                teacher.setMiddleName(emptyToNull(req.getParameter("middleName")));
                teacher.setEmail(required(req.getParameter("email"), "Email"));
                teacher.setAcademicTitle(emptyToNull(req.getParameter("academicTitle")));
                teacher.setDegree(emptyToNull(req.getParameter("degree")));

                if (isNew) {
                    teacherDao.create(teacher);
                    Flash.success(req, "Викладача " + teacher.getFullName() + " успішно додано!");
                } else if (teacherDao.findById(teacher.getTeacherId()) == null) {
                    Flash.error(req, "Викладача для редагування не знайдено!");
                } else {
                    teacherDao.update(teacher);
                    Flash.success(req, "Дані викладача успішно оновлено!");
                }

            } else if ("delete".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                Teacher teacher = teacherDao.findById(id);
                if (teacher != null) {
                    teacherDao.delete(id);
                    Flash.success(req, "Викладача " + teacher.getFullName() + " успішно видалено!");
                } else {
                    Flash.error(req, "Викладача з ID " + id + " не знайдено!");
                }
            }
        } catch (SQLException e) {
            // 1451: викладач є куратором групи (on delete restrict)
            if (e.getErrorCode() == 1451) {
                Flash.error(req, "Викладача не можна видалити, поки він є куратором хоча б однієї групи!");
            } else {
                Flash.error(req, ErrorMessages.fromSql(e));
            }
        } catch (IllegalArgumentException e) {
            Flash.error(req, e instanceof NumberFormatException ? "Некоректне числове значення!" : e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/teachers");
    }
}
