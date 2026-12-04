package libralink.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens one shared JDBC connection to the MySQL database running in Docker. */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3307/libralink?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "libralink";
    private static final String PASSWORD = "libralink123";

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    /** Some database work that must run as one transaction. */
    public interface Work {
        void run() throws SQLException;
    }

    /** Runs several SQL statements together: either all of them are saved, or none. */
    public static void transaction(Work work) throws SQLException {
        Connection c = getConnection();
        if (!c.getAutoCommit()) {      // already inside a transaction: just join it
            work.run();
            return;
        }
        c.setAutoCommit(false);
        try {
            work.run();
            c.commit();
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }
}
