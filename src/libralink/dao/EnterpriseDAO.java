package libralink.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import libralink.model.Enterprise;

public class EnterpriseDAO implements DAO<Enterprise> {

    private static final String SELECT =
            "SELECT e.*, n.name AS network_name FROM enterprise e JOIN network n ON n.id = e.network_id ";

    @Override
    public List<Enterprise> getAll() throws SQLException {
        return query(SELECT + "ORDER BY e.id", null);
    }

    /** All enterprises of one type ("Library" or "Distributor"). */
    public List<Enterprise> getByType(String type) throws SQLException {
        return query(SELECT + "WHERE e.type = ? ORDER BY e.name", type);
    }

    private List<Enterprise> query(String sql, String type) throws SQLException {
        List<Enterprise> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            if (type != null) {
                ps.setString(1, type);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Enterprise(rs.getInt("id"), rs.getString("name"), rs.getString("type"),
                            rs.getInt("network_id"), rs.getString("network_name")));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(Enterprise e) throws SQLException {
        String sql = "INSERT INTO enterprise (name, type, network_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getType());
            ps.setInt(3, e.getNetworkId());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Enterprise e) throws SQLException {
        String sql = "UPDATE enterprise SET name = ?, type = ?, network_id = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getType());
            ps.setInt(3, e.getNetworkId());
            ps.setInt(4, e.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM enterprise WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
