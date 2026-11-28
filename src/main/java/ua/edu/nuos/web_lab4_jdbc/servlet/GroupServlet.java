package ua.edu.nuos.web_lab4_jdbc.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.dao.GroupDao;
import ua.edu.nuos.web_lab4_jdbc.dao.TeacherDao;
import ua.edu.nuos.web_lab4_jdbc.model.AcademicGroup;
import ua.edu.nuos.web_lab4_jdbc.util.ErrorMessages;
import ua.edu.nuos.web_lab4_jdbc.util.Flash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.emptyToNull;
import static ua.edu.nuos.web_lab4_jdbc.util.FormUtils.required;

@WebServlet(name = "GroupServlet", value = "/groups")
public class GroupServlet extends HttpServlet {
    private GroupDao groupDao;
    private TeacherDao teacherDao;

    @Override
    public void init() {
        DatabaseConfig config = new DatabaseConfig();
        groupDao = new GroupDao(config);
        teacherDao = new TeacherDao(config);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            // список викладачів потрібен для випадного списку «Куратор»
            req.setAttribute("teachers", teacherDao.findAll());

            if ("find".equals(action)) {
                try {
                    long id = Long.parseLong(req.getParameter("id"));
                    AcademicGroup group = groupDao.findById(id);

                    if (group != null) {
                        req.setAttribute("groups", Collections.singletonList(group));
                    } else {
                        req.setAttribute("groups", Collections.emptyList());
                        req.setAttribute("errorMessage", "Групу з ID " + id + " не знайдено!");
                    }
                } catch (NumberFormatException e) {
                    req.setAttribute("errorMessage", "Некоректний ID для пошуку!");
                    req.setAttribute("groups", groupDao.findAll());
                }
            } else {
                if ("edit".equals(action)) {
                    try {
                        long id = Long.parseLong(req.getParameter("id"));
                        AcademicGroup group = groupDao.findById(id);

                        if (group != null) {
                            req.setAttribute("group", group);
                        } else {
                            req.setAttribute("errorMessage", "Групу з ID " + id + " не знайдено!");
                        }
                    } catch (NumberFormatException e) {
                        req.setAttribute("errorMessage", "Некоректний ID!");
                    }
                }
                req.setAttribute("groups", groupDao.findAll());
            }
        } catch (SQLException e) {
            req.setAttribute("errorMessage", ErrorMessages.fromSql(e));
            req.setAttribute("groups", Collections.emptyList());
        }

        Flash.moveToRequest(req);
        req.getRequestDispatcher("/WEB-INF/views/groups.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("save".equals(action)) {
                String groupIdParam = req.getParameter("groupId");
                boolean isNew = groupIdParam == null || groupIdParam.isBlank();

                AcademicGroup group = new AcademicGroup();
                if (!isNew) {
                    group.setGroupId(Long.parseLong(groupIdParam));
                }
                group.setName(required(req.getParameter("name"), "Шифр групи"));
                group.setAdmissionYear(Integer.parseInt(required(req.getParameter("admissionYear"), "Рік вступу")));
                group.setSpecialtyCode(emptyToNull(req.getParameter("specialtyCode")));
                group.setDepartmentName(emptyToNull(req.getParameter("departmentName")));
                group.setCuratorTeacherId(Long.parseLong(required(req.getParameter("curatorTeacherId"), "Куратор")));

                if (isNew) {
                    groupDao.create(group);
                    Flash.success(req, "Групу " + group.getName() + " успішно додано!");
                } else if (groupDao.findById(group.getGroupId()) == null) {
                    Flash.error(req, "Групу для редагування не знайдено!");
                } else {
                    groupDao.update(group);
                    Flash.success(req, "Дані групи успішно оновлено!");
                }

            } else if ("delete".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                AcademicGroup group = groupDao.findById(id);
                if (group != null) {
                    groupDao.delete(id);
                    Flash.success(req, "Групу " + group.getName() + " успішно видалено!");
                } else {
                    Flash.error(req, "Групу з ID " + id + " не знайдено!");
                }
            }
        } catch (SQLException e) {
            // 1451: у групі ще є студенти (on delete restrict)
            if (e.getErrorCode() == 1451) {
                Flash.error(req, "Групу не можна видалити, поки в ній є студенти!");
            } else {
                Flash.error(req, ErrorMessages.fromSql(e));
            }
        } catch (IllegalArgumentException e) {
            Flash.error(req, e instanceof NumberFormatException ? "Некоректне числове значення!" : e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/groups");
    }
}
