package libralink.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import libralink.model.Book;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Saves work requests and moves them through their steps (updating book stock where needed). */
public class WorkRequestDAO implements DAO<WorkRequest> {

    private static final String SELECT =
            "SELECT r.*, u.full_name AS sender_name, f.name AS from_name, t.name AS to_name, b.title "
            + "FROM work_request r "
            + "JOIN user_account u ON u.id = r.sender_id "
            + "JOIN enterprise f ON f.id = r.from_enterprise_id "
            + "JOIN enterprise t ON t.id = r.to_enterprise_id "
            + "JOIN book b ON b.id = r.book_id ";

    private final BookDAO bookDAO = new BookDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    // ===================== CRUD =====================

    @Override
    public List<WorkRequest> getAll() throws SQLException {
        return query(SELECT + "ORDER BY r.id DESC");
    }

    /** Requests of one type sent TO an enterprise. */
    public List<WorkRequest> getIncoming(String type, int enterpriseId) throws SQLException {
        return query(SELECT + "WHERE r.type = ? AND r.to_enterprise_id = ? ORDER BY r.id DESC", type, enterpriseId);
    }

    /** Requests of one type sent FROM an enterprise. */
    public List<WorkRequest> getOutgoing(String type, int enterpriseId) throws SQLException {
        return query(SELECT + "WHERE r.type = ? AND r.from_enterprise_id = ? ORDER BY r.id DESC", type, enterpriseId);
    }

    /** Requests of one type sent from OR to an enterprise. */
    public List<WorkRequest> getForEnterprise(String type, int enterpriseId) throws SQLException {
        return query(SELECT + "WHERE r.type = ? AND (r.from_enterprise_id = ? OR r.to_enterprise_id = ?) "
                + "ORDER BY r.id DESC", type, enterpriseId, enterpriseId);
    }

    public List<WorkRequest> getBySender(String type, int userId) throws SQLException {
        return query(SELECT + "WHERE r.type = ? AND r.sender_id = ? ORDER BY r.id DESC", type, userId);
    }

    private List<WorkRequest> query(String sql, Object... params) throws SQLException {
        List<WorkRequest> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp date = rs.getTimestamp("request_date");
                    list.add(new WorkRequest(rs.getInt("id"), rs.getString("type"), rs.getString("status"),
                            rs.getInt("sender_id"), rs.getString("sender_name"),
                            rs.getInt("from_enterprise_id"), rs.getString("from_name"),
                            rs.getInt("to_enterprise_id"), rs.getString("to_name"),
                            rs.getInt("book_id"), rs.getString("title"), rs.getInt("quantity"),
                            rs.getString("message"), date == null ? null : date.toLocalDateTime()));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(WorkRequest r) throws SQLException {
        String sql = "INSERT INTO work_request (type, status, sender_id, from_enterprise_id, to_enterprise_id, "
                + "book_id, quantity, message) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, r.getType());
            ps.setString(2, r.getStatus());
            ps.setInt(3, r.getSenderId());
            ps.setInt(4, r.getFromEnterpriseId());
            ps.setInt(5, r.getToEnterpriseId());
            ps.setInt(6, r.getBookId());
            ps.setInt(7, r.getQuantity());
            ps.setString(8, r.getMessage());
            ps.executeUpdate();
        }
    }

    /** Saves a new status for the request. */
    @Override
    public void update(WorkRequest r) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE work_request SET status = ?, message = ? WHERE id = ?")) {
            ps.setString(1, r.getStatus());
            ps.setString(2, r.getMessage());
            ps.setInt(3, r.getId());
            ps.executeUpdate();
        }
    }

    public void setStatus(int requestId, String status) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE work_request SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("DELETE FROM work_request WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Stops an action if the request is not at the right step (reads the latest status from the database). */
    private void checkStatus(WorkRequest r, String expected) throws SQLException {
        String current = null;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "SELECT status FROM work_request WHERE id = ?")) {
            ps.setInt(1, r.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    current = rs.getString("status");
                }
            }
        }
        if (current == null) {
            throw new IllegalStateException("This request no longer exists.");
        }
        if (!current.equals(expected)) {
            throw new IllegalStateException("This request is '" + current
                    + "'. This action only works when it is '" + expected + "'.");
        }
    }

    private static void checkQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }

    // ===================== 1. Hold: Patron -> Librarian =====================

    /**
     * Patron asks for a book. A hold is allowed even if no copy is on the shelf right now
     * (that is what a hold is for), but only one waiting hold per patron and book.
     */
    public void placeHold(User patron, int bookId, String note) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM work_request WHERE type = ? AND status = 'Pending' AND sender_id = ? AND book_id = ?")) {
            ps.setString(1, WorkRequest.HOLD);
            ps.setInt(2, patron.getId());
            ps.setInt(3, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new IllegalStateException("You already have a hold waiting for this book.");
                }
            }
        }
        insert(new WorkRequest(WorkRequest.HOLD, "Pending", patron.getId(), patron.getEnterpriseId(),
                patron.getEnterpriseId(), bookId, 1, note));
    }

    /** Librarian gives the book to the patron: a loan is created and one copy leaves the shelf. */
    public void issueHold(WorkRequest r) throws SQLException {
        checkStatus(r, "Pending");
        DBConnection.transaction(() -> {
            loanDAO.issueBook(r.getBookId(), r.getSenderId());
            setStatus(r.getId(), "Issued");
        });
    }

    public void cancelHold(WorkRequest r) throws SQLException {
        checkStatus(r, "Pending");
        delete(r.getId());
    }

    /** Used for any request that can be turned down at its first step. */
    public void reject(WorkRequest r, String expectedStatus) throws SQLException {
        checkStatus(r, expectedStatus);
        setStatus(r.getId(), "Rejected");
    }

    // ===================== 2. Inter-Library Loan: Library -> Library =====================

    public void requestIll(User librarian, int bookId, int lenderLibraryId, int quantity, String note)
            throws SQLException {
        checkQuantity(quantity);
        insert(new WorkRequest(WorkRequest.ILL, "Requested", librarian.getId(), librarian.getEnterpriseId(),
                lenderLibraryId, bookId, quantity, note));
    }

    /** The lending library sends the copies: its stock goes down, the borrower's goes up. */
    public void approveIll(WorkRequest r) throws SQLException {
        checkStatus(r, "Requested");
        Book book = bookDAO.getById(r.getBookId());
        DBConnection.transaction(() -> {
            bookDAO.changeQuantity(book.getId(), -r.getQuantity());
            bookDAO.addCopies(book, r.getFromEnterpriseId(), r.getQuantity());
            setStatus(r.getId(), "Approved");
        });
    }

    /** The borrowing library sends the copies back: its stock goes down, the lender's goes up. */
    public void returnIll(WorkRequest r) throws SQLException {
        checkStatus(r, "Approved");
        Book lenderBook = bookDAO.getById(r.getBookId());
        Book borrowerBook = bookDAO.getByIsbn(lenderBook.getIsbn(), r.getFromEnterpriseId());
        if (borrowerBook == null || borrowerBook.getQuantity() < r.getQuantity()) {
            throw new IllegalStateException("Not all borrowed copies are on your shelf. "
                    + "Wait until they are returned by your patrons.");
        }
        DBConnection.transaction(() -> {
            bookDAO.changeQuantity(borrowerBook.getId(), -r.getQuantity());
            bookDAO.changeQuantity(lenderBook.getId(), r.getQuantity());
            setStatus(r.getId(), "Returned");
        });
    }

    // ===================== 3. Purchase Order: Library -> Distributor =====================

    public void requestPurchase(User librarian, int distributorBookId, int quantity, String note)
            throws SQLException {
        checkQuantity(quantity);
        Book book = bookDAO.getById(distributorBookId);
        insert(new WorkRequest(WorkRequest.PURCHASE_ORDER, "Pending Approval", librarian.getId(),
                librarian.getEnterpriseId(), book.getEnterpriseId(), distributorBookId, quantity, note));
    }

    /** Library Admin agrees to spend the money. */
    public void approvePurchase(WorkRequest r) throws SQLException {
        checkStatus(r, "Pending Approval");
        setStatus(r.getId(), "Approved");
    }

    /** Distributor ships: warehouse stock goes down, library stock goes up. */
    public void shipPurchase(WorkRequest r) throws SQLException {
        checkStatus(r, "Approved");
        Book book = bookDAO.getById(r.getBookId());
        DBConnection.transaction(() -> {
            bookDAO.changeQuantity(book.getId(), -r.getQuantity());
            bookDAO.addCopies(book, r.getFromEnterpriseId(), r.getQuantity());
            setStatus(r.getId(), "Shipped");
        });
    }

    /**
     * Distributor turns down an approved order (e.g. not enough stock) and says why.
     * The reason is added after the librarian's note, so nothing is lost.
     */
    public void rejectPurchaseByDistributor(WorkRequest r, String reason) throws SQLException {
        checkStatus(r, "Approved");
        String note = r.getMessage() == null || r.getMessage().isEmpty() ? "" : r.getMessage() + " | ";
        String message = note + "Rejected: " + (reason.isEmpty() ? "no reason given" : reason);
        if (message.length() > 255) {               // the message column holds 255 characters
            message = message.substring(0, 255);
        }
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE work_request SET status = ?, message = ? WHERE id = ?")) {
            ps.setString(1, "Rejected by Distributor");
            ps.setString(2, message);
            ps.setInt(3, r.getId());
            ps.executeUpdate();
        }
    }

    // ===================== 4. Damaged Return: Library -> Distributor =====================

    /** Damaged copies are taken off the library shelf straight away. */
    public void reportDamaged(User librarian, int bookId, int distributorId, int quantity, String note)
            throws SQLException {
        checkQuantity(quantity);
        DBConnection.transaction(() -> {
            bookDAO.changeQuantity(bookId, -quantity);
            insert(new WorkRequest(WorkRequest.DAMAGED_RETURN, "Reported", librarian.getId(),
                    librarian.getEnterpriseId(), distributorId, bookId, quantity, note));
        });
    }

    /** Distributor sends new copies from its warehouse to the library. */
    public void replaceDamaged(WorkRequest r) throws SQLException {
        checkStatus(r, "Reported");
        Book libraryBook = bookDAO.getById(r.getBookId());
        Book warehouseBook = bookDAO.getByIsbn(libraryBook.getIsbn(), r.getToEnterpriseId());
        if (warehouseBook == null) {
            throw new IllegalStateException("The warehouse does not stock this book. Add it to the inventory first.");
        }
        DBConnection.transaction(() -> {
            bookDAO.changeQuantity(warehouseBook.getId(), -r.getQuantity());
            bookDAO.changeQuantity(libraryBook.getId(), r.getQuantity());
            setStatus(r.getId(), "Replaced");
        });
    }

    // ===================== Charts =====================

    /** For the chart: how many requests of one type are in each status. */
    public Map<String, Integer> countByStatus(String type, Integer enterpriseId) throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM work_request WHERE type = ? "
                + (enterpriseId == null ? "" : "AND (from_enterprise_id = ? OR to_enterprise_id = ?) ")
                + "GROUP BY status ORDER BY status";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, type);
            if (enterpriseId != null) {
                ps.setInt(2, enterpriseId);
                ps.setInt(3, enterpriseId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("status"), rs.getInt("total"));
                }
            }
        }
        return result;
    }

    /** For the chart: how many requests of each type exist. */
    public Map<String, Integer> countByType() throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT type, COUNT(*) AS total FROM work_request GROUP BY type ORDER BY type";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("type"), rs.getInt("total"));
            }
        }
        return result;
    }
}
