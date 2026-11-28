package ua.edu.nuos.web_lab4_jdbc.dao;

import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao implements CrudDao<Student> {
    // спільна частина select: студент + шифр його групи
    private static final String SELECT_WITH_GROUP =
            "select s.*, g.name as group_name "
            + "from students s join academic_groups g on g.group_id = s.group_id ";

    // запит 1: студенти вибраної групи
    public static final String SQL_BY_GROUP = SELECT_WITH_GROUP
            + "where s.group_id = ? order by s.last_name, s.first_name";

    // запит 4: пошук студентів за частиною прізвища
    public static final String SQL_SEARCH_BY_LAST_NAME = SELECT_WITH_GROUP
            + "where s.last_name like concat('%', ?, '%') order by s.last_name";

    private final DatabaseConfig config;

    public StudentDao(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public void create(Student student) throws SQLException {
        String sql = "insert into students (group_id, last_name, first_name, middle_name, email, student_card_no, is_headman) "
                + "values (?, ?, ?, ?, ?, ?, ?)";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, student);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(SELECT_WITH_GROUP + "order by g.name, s.last_name, s.first_name")) {
            while (rs.next()) {
                students.add(map(rs));
            }
        }
        return students;
    }

    @Override
    public Student findById(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_WITH_GROUP + "where s.student_id = ?")) {
            ps.setLong(1, id);
            try(ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(Student student) throws SQLException {
        String sql = "update students set group_id = ?, last_name = ?, first_name = ?, middle_name = ?, "
                + "email = ?, student_card_no = ?, is_headman = ? where student_id = ?";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, student);
            ps.setLong(8, student.getStudentId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement("delete from students where student_id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Student> findByGroup(long groupId) throws SQLException {
        return findListWithParam(SQL_BY_GROUP, groupId);
    }

    public List<Student> searchByLastName(String part) throws SQLException {
        return findListWithParam(SQL_SEARCH_BY_LAST_NAME, part);
    }

    public int count() throws SQLException {
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("select count(*) from students")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<Student> findListWithParam(String sql, Object param) throws SQLException {
        List<Student> students = new ArrayList<>();
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, param);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(map(rs));
                }
            }
        }
        return students;
    }

    private void fillStatement(PreparedStatement ps, Student student) throws SQLException {
        ps.setLong(1, student.getGroupId());
        ps.setString(2, student.getLastName());
        ps.setString(3, student.getFirstName());
        ps.setString(4, student.getMiddleName());
        ps.setString(5, student.getEmail());
        ps.setString(6, student.getStudentCardNo());
        ps.setBoolean(7, student.isHeadman());
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getLong("student_id"),
                rs.getLong("group_id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("middle_name"),
                rs.getString("email"),
                rs.getString("student_card_no"),
                rs.getBoolean("is_headman"),
                rs.getString("group_name"));
    }
}
