package ua.edu.nuos.web_lab4_jdbc.dao;

import ua.edu.nuos.web_lab4_jdbc.config.DatabaseConfig;
import ua.edu.nuos.web_lab4_jdbc.model.AcademicGroup;
import ua.edu.nuos.web_lab4_jdbc.model.GroupStats;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupDao implements CrudDao<AcademicGroup> {
    // спільна частина select: група + ПІБ куратора
    private static final String SELECT_WITH_CURATOR =
            "select g.*, concat(t.last_name, ' ', t.first_name) as curator_name "
            + "from academic_groups g join teachers t on t.teacher_id = g.curator_teacher_id ";

    // запит 2: групи, які курує вибраний викладач
    public static final String SQL_BY_CURATOR = SELECT_WITH_CURATOR
            + "where g.curator_teacher_id = ? order by g.name";

    // спільна частина запитів 3 і 6: куратор, кількість студентів і староста групи
    private static final String STATISTICS_BASE =
            "select g.name, g.admission_year, concat(t.last_name, ' ', t.first_name) as curator, "
            + "count(s.student_id) as students_count, "
            + "max(case when s.is_headman then concat(s.last_name, ' ', s.first_name) end) as headman "
            + "from academic_groups g "
            + "join teachers t on t.teacher_id = g.curator_teacher_id "
            + "left join students s on s.group_id = g.group_id ";

    private static final String STATISTICS_GROUP_BY =
            "group by g.group_id, g.name, g.admission_year, t.last_name, t.first_name order by g.name";

    // запит 3: статистика по всіх групах
    public static final String SQL_STATISTICS = STATISTICS_BASE + STATISTICS_GROUP_BY;

    // запит 6: та сама статистика, але лише для груп вибраного року вступу
    public static final String SQL_STATISTICS_BY_YEAR = STATISTICS_BASE
            + "where g.admission_year = ? " + STATISTICS_GROUP_BY;

    private final DatabaseConfig config;

    public GroupDao(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public void create(AcademicGroup group) throws SQLException {
        String sql = "insert into academic_groups (name, admission_year, specialty_code, department_name, curator_teacher_id) "
                + "values (?, ?, ?, ?, ?)";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, group);
            ps.executeUpdate();
        }
    }

    @Override
    public List<AcademicGroup> findAll() throws SQLException {
        List<AcademicGroup> groups = new ArrayList<>();
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(SELECT_WITH_CURATOR + "order by g.name")) {
            while (rs.next()) {
                groups.add(map(rs));
            }
        }
        return groups;
    }

    @Override
    public AcademicGroup findById(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_WITH_CURATOR + "where g.group_id = ?")) {
            ps.setLong(1, id);
            try(ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void update(AcademicGroup group) throws SQLException {
        String sql = "update academic_groups set name = ?, admission_year = ?, specialty_code = ?, "
                + "department_name = ?, curator_teacher_id = ? where group_id = ?";
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, group);
            ps.setLong(6, group.getGroupId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement("delete from academic_groups where group_id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<AcademicGroup> findByCurator(long teacherId) throws SQLException {
        List<AcademicGroup> groups = new ArrayList<>();
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_BY_CURATOR)) {
            ps.setLong(1, teacherId);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    groups.add(map(rs));
                }
            }
        }
        return groups;
    }

    public List<GroupStats> getStatistics() throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_STATISTICS)) {
            return readStatistics(ps);
        }
    }

    public List<GroupStats> getStatisticsByYear(int year) throws SQLException {
        try(Connection conn = config.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_STATISTICS_BY_YEAR)) {
            ps.setInt(1, year);
            return readStatistics(ps);
        }
    }

    public int count() throws SQLException {
        try(Connection conn = config.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("select count(*) from academic_groups")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<GroupStats> readStatistics(PreparedStatement ps) throws SQLException {
        List<GroupStats> stats = new ArrayList<>();
        try(ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.add(new GroupStats(
                        rs.getString("name"),
                        rs.getInt("admission_year"),
                        rs.getString("curator"),
                        rs.getInt("students_count"),
                        rs.getString("headman")));
            }
        }
        return stats;
    }

    private void fillStatement(PreparedStatement ps, AcademicGroup group) throws SQLException {
        ps.setString(1, group.getName());
        ps.setInt(2, group.getAdmissionYear());
        ps.setString(3, group.getSpecialtyCode());
        ps.setString(4, group.getDepartmentName());
        ps.setLong(5, group.getCuratorTeacherId());
    }

    private AcademicGroup map(ResultSet rs) throws SQLException {
        return new AcademicGroup(
                rs.getLong("group_id"),
                rs.getString("name"),
                rs.getInt("admission_year"),
                rs.getString("specialty_code"),
                rs.getString("department_name"),
                rs.getLong("curator_teacher_id"),
                rs.getString("curator_name"));
    }
}
