package libralink.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import libralink.model.Book;

public class BookDAO implements DAO<Book> {

    @Override
    public List<Book> getAll() throws SQLException {
        return query("SELECT * FROM book ORDER BY enterprise_id, title");
    }

    /** Books of one library or distributor. */
    public List<Book> getByEnterprise(int enterpriseId) throws SQLException {
        return query("SELECT * FROM book WHERE enterprise_id = ? ORDER BY title", enterpriseId);
    }

    /** Search one library's books by title or author. */
    public List<Book> search(int enterpriseId, String keyword) throws SQLException {
        String like = "%" + keyword.trim() + "%";
        return query("SELECT * FROM book WHERE enterprise_id = ? AND (title LIKE ? OR author LIKE ?) ORDER BY title",
                enterpriseId, like, like);
    }

    public Book getById(int id) throws SQLException {
        List<Book> list = query("SELECT * FROM book WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Book getByIsbn(String isbn, int enterpriseId) throws SQLException {
        List<Book> list = query("SELECT * FROM book WHERE isbn = ? AND enterprise_id = ?", isbn, enterpriseId);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Book> query(String sql, Object... params) throws SQLException {
        List<Book> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Book(rs.getInt("id"), rs.getString("isbn"), rs.getString("title"),
                            rs.getString("author"), rs.getDouble("price"), rs.getInt("quantity"),
                            rs.getInt("enterprise_id")));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(Book b) throws SQLException {
        String sql = "INSERT INTO book (isbn, title, author, price, quantity, enterprise_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setDouble(4, b.getPrice());
            ps.setInt(5, b.getQuantity());
            ps.setInt(6, b.getEnterpriseId());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Book b) throws SQLException {
        String sql = "UPDATE book SET isbn = ?, title = ?, author = ?, price = ?, quantity = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setDouble(4, b.getPrice());
            ps.setInt(5, b.getQuantity());
            ps.setInt(6, b.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM book WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Adds (or removes, if negative) copies. Refuses to go below zero. */
    public void changeQuantity(int bookId, int change) throws SQLException {
        String sql = "UPDATE book SET quantity = quantity + ? WHERE id = ? AND quantity + ? >= 0";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, change);
            ps.setInt(2, bookId);
            ps.setInt(3, change);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Not enough copies available.");
            }
        }
    }

    /** Gives copies of a book to an enterprise. Creates the book there if it does not have it yet. */
    public void addCopies(Book source, int enterpriseId, int quantity) throws SQLException {
        Book existing = getByIsbn(source.getIsbn(), enterpriseId);
        if (existing != null) {
            changeQuantity(existing.getId(), quantity);
        } else {
            insert(new Book(0, source.getIsbn(), source.getTitle(), source.getAuthor(), source.getPrice(),
                    quantity, enterpriseId));
        }
    }
}
