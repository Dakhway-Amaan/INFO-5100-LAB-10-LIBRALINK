package libralink.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import libralink.model.User;

public class UserDAO implements DAO<User> {

    private static final String SELECT =
            "SELECT u.*, e.name AS enterprise_name FROM user_account u "
            + "LEFT JOIN enterprise e ON e.id = u.enterprise_id ";

    /** Returns the user if the username and password match, otherwise null. */
    public User login(String username, String password) throws SQLException {
        List<User> list = query(SELECT + "WHERE u.username = ? AND u.password = ?", username, password);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<User> getAll() throws SQLException {
        return query(SELECT + "ORDER BY u.id");
    }

    public List<User> getByEnterprise(int enterpriseId) throws SQLException {
        return query(SELECT + "WHERE u.enterprise_id = ? ORDER BY u.id", enterpriseId);
    }

    private List<User> query(String sql, Object... params) throws SQLException {
        List<User> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int enterpriseId = rs.getInt("enterprise_id");
                    Integer enterprise = rs.wasNull() ? null : enterpriseId;
                    list.add(new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                            rs.getString("full_name"), rs.getString("role"), enterprise,
                            rs.getString("enterprise_name")));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO user_account (username, password, full_name, role, enterprise_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            fill(ps, u);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(User u) throws SQLException {
        String sql = "UPDATE user_account SET username = ?, password = ?, full_name = ?, role = ?, "
                + "enterprise_id = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            fill(ps, u);
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, User u) throws SQLException {
        ps.setString(1, u.getUsername());
        ps.setString(2, u.getPassword());
        ps.setString(3, u.getFullName());
        ps.setString(4, u.getRole());
        if (u.getEnterpriseId() == null) {
            ps.setNull(5, Types.INTEGER);
        } else {
            ps.setInt(5, u.getEnterpriseId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM user_account WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
