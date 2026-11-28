package ua.edu.nuos.web_lab4_jdbc.dao;

import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDao implements CrudDao<Teacher> {
    // запит 5: викладачі, які не курують жодної групи
    public static final String SQL_WITHOUT_GROUPS =
            "select t.* from teachers t "
            + "left join academic_groups g on g.curator_teacher_id = t.teacher_id "
            + "where g.group_id is null order by t.last_name";

    private final DatabaseConfig config;

    public TeacherDao(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public void create(Teacher teacher) throws SQLException {
        String sql = "insert into teachers (last_name, first_name, middle_name, email, academic_title, degree) "
                + "values (?, ?, ?, ?, ?, ?)";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, teacher);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Teacher> findAll() throws SQLException {
        return findList("select * from teachers order by last_name, first_name");
    }

    @Override
    public Teacher findById(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement("select * from teachers where teacher_id = ?")) {
            ps.setLong(1, id);
            try(ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Teacher teacher) throws SQLException {
        String sql = "update teachers set last_name = ?, first_name = ?, middle_name = ?, email = ?, "
                + "academic_title = ?, degree = ? where teacher_id = ?";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, teacher);
            ps.setLong(7, teacher.getTeacherId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement("delete from teachers where teacher_id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Teacher> findWithoutGroups() throws SQLException {
        return findList(SQL_WITHOUT_GROUPS);
    }

    public int count() throws SQLException {
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("select count(*) from teachers")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<Teacher> findList(String sql) throws SQLException {
        List<Teacher> teachers = new ArrayList<>();
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                teachers.add(map(rs));
            }
        }
        return teachers;
    }

    private void fillStatement(PreparedStatement ps, Teacher teacher) throws SQLException {
        ps.setString(1, teacher.getLastName());
        ps.setString(2, teacher.getFirstName());
        ps.setString(3, teacher.getMiddleName());
        ps.setString(4, teacher.getEmail());
        ps.setString(5, teacher.getAcademicTitle());
        ps.setString(6, teacher.getDegree());
    }

    private Teacher map(ResultSet rs) throws SQLException {
        return new Teacher(
                rs.getLong("teacher_id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("middle_name"),
                rs.getString("email"),
                rs.getString("academic_title"),
                rs.getString("degree"));
    }
}
