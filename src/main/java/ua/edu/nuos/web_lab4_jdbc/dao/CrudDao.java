package ua.edu.nuos.web_lab4_jdbc.dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudDao<T> {
    void create(T object) throws SQLException;
    List<T> findAll() throws SQLException;
    T findById(long id) throws SQLException;
    void update(T object) throws SQLException;
    void delete(long id) throws SQLException;
}
