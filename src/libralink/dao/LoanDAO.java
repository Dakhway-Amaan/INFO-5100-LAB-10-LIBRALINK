package libralink.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import libralink.model.Loan;

public class LoanDAO implements DAO<Loan> {

    private static final String SELECT =
            "SELECT l.*, b.title, u.full_name FROM loan l "
            + "JOIN book b ON b.id = l.book_id "
            + "JOIN user_account u ON u.id = l.patron_id ";

    @Override
    public List<Loan> getAll() throws SQLException {
        return query(SELECT + "ORDER BY l.id DESC");
    }

    /** Loans of one library (newest first, open loans on top). */
    public List<Loan> getByLibrary(int libraryId) throws SQLException {
        return query(SELECT + "WHERE b.enterprise_id = ? ORDER BY (l.return_date IS NULL) DESC, l.id DESC", libraryId);
    }

    public List<Loan> getByPatron(int patronId) throws SQLException {
        return query(SELECT + "WHERE l.patron_id = ? ORDER BY l.id DESC", patronId);
    }

    private List<Loan> query(String sql, Object... params) throws SQLException {
        List<Loan> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date returned = rs.getDate("return_date");
                    list.add(new Loan(rs.getInt("id"), rs.getInt("book_id"), rs.getString("title"),
                            rs.getInt("patron_id"), rs.getString("full_name"),
                            rs.getDate("issue_date").toLocalDate(), rs.getDate("due_date").toLocalDate(),
                            returned == null ? null : returned.toLocalDate(),
                            rs.getDouble("fine_amount"), rs.getBoolean("fine_paid")));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(Loan l) throws SQLException {
        String sql = "INSERT INTO loan (book_id, patron_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, l.getBookId());
            ps.setInt(2, l.getPatronId());
            ps.setDate(3, Date.valueOf(l.getIssueDate()));
            ps.setDate(4, Date.valueOf(l.getDueDate()));
            ps.executeUpdate();
        }
    }

    /** Saves the return date and fine of a loan. */
    @Override
    public void update(Loan l) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE loan SET return_date = ?, fine_amount = ?, fine_paid = ? WHERE id = ?")) {
            ps.setDate(1, l.getReturnDate() == null ? null : Date.valueOf(l.getReturnDate()));
            ps.setDouble(2, l.getFineAmount());
            ps.setBoolean(3, l.isFinePaid());
            ps.setInt(4, l.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM loan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Lends a book: one copy leaves the shelf and a 14-day loan is created. */
    public void issueBook(int bookId, int patronId) throws SQLException {
        if (hasUnpaidFine(patronId)) {
            throw new IllegalStateException("This patron has an unpaid fine. They must pay it before borrowing again.");
        }
        DBConnection.transaction(() -> {
            new BookDAO().changeQuantity(bookId, -1);
            insert(new Loan(0, bookId, null, patronId, null, LocalDate.now(),
                    LocalDate.now().plusDays(Loan.LOAN_DAYS), null, 0, false));
        });
    }

    /** Book comes back: set the return date, add a fine if late, put the copy back on the shelf. */
    public double returnBook(Loan loan) throws SQLException {
        long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
        double fine = daysLate > 0 ? daysLate * Loan.FINE_PER_DAY : 0;
        DBConnection.transaction(() -> {
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                    "UPDATE loan SET return_date = ?, fine_amount = ? WHERE id = ? AND return_date IS NULL")) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setDouble(2, fine);
                ps.setInt(3, loan.getId());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException("This book has already been returned.");
                }
            }
            new BookDAO().changeQuantity(loan.getBookId(), 1);
            // close the hold that this loan came from (walk-in loans have no hold, so nothing changes)
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                    "UPDATE work_request SET status = 'Returned' WHERE type = 'Hold' AND status = 'Issued' "
                    + "AND sender_id = ? AND book_id = ? ORDER BY id LIMIT 1")) {
                ps.setInt(1, loan.getPatronId());
                ps.setInt(2, loan.getBookId());
                ps.executeUpdate();
            }
        });
        return fine;
    }

    /** Marks the fine of a loan as paid. */
    public void payFine(Loan loan) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE loan SET fine_paid = TRUE WHERE id = ? AND fine_amount > 0 AND fine_paid = FALSE")) {
            ps.setInt(1, loan.getId());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("This loan has no unpaid fine.");
            }
        }
    }

    public boolean hasUnpaidFine(int patronId) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM loan WHERE patron_id = ? AND fine_amount > 0 AND fine_paid = FALSE")) {
            ps.setInt(1, patronId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** For the chart: how many times each book of a library was borrowed. */
    public Map<String, Integer> countByBook(int libraryId) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT b.title, COUNT(*) AS total FROM loan l JOIN book b ON b.id = l.book_id "
                + "WHERE b.enterprise_id = ? GROUP BY b.title ORDER BY total DESC, b.title";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, libraryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("title"), rs.getInt("total"));
                }
            }
        }
        return result;
    }
}
