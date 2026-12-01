package libralink.dao;

import java.sql.SQLException;
import java.util.List;

/** The basic CRUD operations every DAO (Data Access Object) provides. */
public interface DAO<T> {

    List<T> getAll() throws SQLException;          // Read

    void insert(T item) throws SQLException;       // Create

    void update(T item) throws SQLException;       // Update

    void delete(int id) throws SQLException;       // Delete
}
