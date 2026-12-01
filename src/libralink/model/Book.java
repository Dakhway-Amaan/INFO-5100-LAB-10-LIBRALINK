package libralink.model;

/** A book title held by one enterprise (a library shelf or a distributor warehouse). */
public class Book {

    private int id;
    private String isbn;
    private String title;
    private String author;
    private double price;
    private int quantity;
    private int enterpriseId;

    public Book(int id, String isbn, String title, String author, double price, int quantity, int enterpriseId) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.price = price;
        this.quantity = quantity;
        this.enterpriseId = enterpriseId;
    }

    public int getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getEnterpriseId() { return enterpriseId; }
}
