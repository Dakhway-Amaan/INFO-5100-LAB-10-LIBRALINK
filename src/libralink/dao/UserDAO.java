package libralink.dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import libralink.model.User;

/** Saves user accounts. Passwords are never stored as plain text, only as a SHA-256 hash. */
public class UserDAO implements DAO<User> {

    private static final String SELECT =
            "SELECT u.*, e.name AS enterprise_name FROM user_account u "
            + "LEFT JOIN enterprise e ON e.id = u.enterprise_id ";

    /** Turns a password into a 64-character SHA-256 hash (the same as MySQL's SHA2(text, 256)). */
    public static String hash(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /** Returns the user if the username and password match, otherwise null. */
    public User login(String username, String password) throws SQLException {
        List<User> list = query(SELECT + "WHERE u.username = ? AND u.password = ?", username, hash(password));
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

    /** Saves a new user. The password in the User object is the plain password typed in the form. */
    @Override
    public void insert(User u) throws SQLException {
        if (u.getPassword() == null || u.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        String sql = "INSERT INTO user_account (username, password, full_name, role, enterprise_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, hash(u.getPassword()));
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getRole());
            setEnterprise(ps, 5, u);
            ps.executeUpdate();
        }
    }

    /** Updates a user. If the password is empty, the current password is kept. */
    @Override
    public void update(User u) throws SQLException {
        boolean newPassword = u.getPassword() != null && !u.getPassword().isEmpty();
        String sql = "UPDATE user_account SET username = ?, full_name = ?, role = ?, enterprise_id = ?"
                + (newPassword ? ", password = ?" : "") + " WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getFullName());
            ps.setString(3, u.getRole());
            setEnterprise(ps, 4, u);
            if (newPassword) {
                ps.setString(5, hash(u.getPassword()));
                ps.setInt(6, u.getId());
            } else {
                ps.setInt(5, u.getId());
            }
            ps.executeUpdate();
        }
    }

    private static void setEnterprise(PreparedStatement ps, int index, User u) throws SQLException {
        if (u.getEnterpriseId() == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, u.getEnterpriseId());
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
