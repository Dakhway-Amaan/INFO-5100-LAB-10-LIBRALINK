package libralink.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import libralink.model.Network;

public class NetworkDAO implements DAO<Network> {

    @Override
    public List<Network> getAll() throws SQLException {
        List<Network> list = new ArrayList<>();
        String sql = "SELECT * FROM network ORDER BY id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Network(rs.getInt("id"), rs.getString("name"), rs.getString("city")));
            }
        }
        return list;
    }

    @Override
    public void insert(Network n) throws SQLException {
        String sql = "INSERT INTO network (name, city) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, n.getName());
            ps.setString(2, n.getCity());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Network n) throws SQLException {
        String sql = "UPDATE network SET name = ?, city = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, n.getName());
            ps.setString(2, n.getCity());
            ps.setInt(3, n.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM network WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
