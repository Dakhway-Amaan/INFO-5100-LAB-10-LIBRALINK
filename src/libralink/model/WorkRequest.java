package libralink.model;

import java.time.LocalDateTime;

/**
 * A request sent from one person/enterprise to another.
 *
 *   Hold:                Patron -> Librarian      Pending -> Issued -> Returned (or Rejected)
 *   Inter-Library Loan:  Library -> Library       Requested -> Approved -> Returned (or Rejected)
 *   Purchase Order:      Library -> Distributor   Pending Approval -> Approved -> Shipped
 *                                                 (or Rejected / Rejected by Distributor)
 *   Damaged Return:      Library -> Distributor   Reported -> Replaced
 */
public class WorkRequest {

    // Types
    public static final String HOLD = "Hold";
    public static final String ILL = "Inter-Library Loan";
    public static final String PURCHASE_ORDER = "Purchase Order";
    public static final String DAMAGED_RETURN = "Damaged Return";

    private int id;
    private String type;
    private String status;
    private int senderId;
    private String senderName;
    private int fromEnterpriseId;
    private String fromName;
    private int toEnterpriseId;
    private String toName;
    private int bookId;
    private String bookTitle;
    private int quantity;
    private String message;
    private LocalDateTime requestDate;

    /** Used when creating a new request. */
    public WorkRequest(String type, String status, int senderId, int fromEnterpriseId, int toEnterpriseId,
                       int bookId, int quantity, String message) {
        this.type = type;
        this.status = status;
        this.senderId = senderId;
        this.fromEnterpriseId = fromEnterpriseId;
        this.toEnterpriseId = toEnterpriseId;
        this.bookId = bookId;
        this.quantity = quantity;
        this.message = message;
    }

    /** Used when reading a request from the database (with the names joined in). */
    public WorkRequest(int id, String type, String status, int senderId, String senderName,
                       int fromEnterpriseId, String fromName, int toEnterpriseId, String toName,
                       int bookId, String bookTitle, int quantity, String message, LocalDateTime requestDate) {
        this(type, status, senderId, fromEnterpriseId, toEnterpriseId, bookId, quantity, message);
        this.id = id;
        this.senderName = senderName;
        this.fromName = fromName;
        this.toName = toName;
        this.bookTitle = bookTitle;
        this.requestDate = requestDate;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public int getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public int getFromEnterpriseId() { return fromEnterpriseId; }
    public String getFromName() { return fromName; }
    public int getToEnterpriseId() { return toEnterpriseId; }
    public String getToName() { return toName; }
    public int getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public int getQuantity() { return quantity; }
    public String getMessage() { return message; }
    public LocalDateTime getRequestDate() { return requestDate; }
}
