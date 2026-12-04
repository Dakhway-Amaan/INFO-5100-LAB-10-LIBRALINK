package libralink.model;

/** Anyone who can log in. The role decides which window they see. */
public class User {

    // Admin roles
    public static final String SYSTEM_ADMIN = "System Admin";
    public static final String LIBRARY_ADMIN = "Library Admin";
    public static final String DISTRIBUTOR_ADMIN = "Distributor Admin";
    // Normal roles
    public static final String LIBRARIAN = "Librarian";
    public static final String PATRON = "Patron";

    public static final String[] ALL_ROLES = {SYSTEM_ADMIN, LIBRARY_ADMIN, DISTRIBUTOR_ADMIN, LIBRARIAN, PATRON};

    private int id;
    private String username;
    private String password;         // from the database: SHA-256 hash; from a form: the typed password
    private String fullName;
    private String role;
    private Integer enterpriseId;     // null for the System Admin
    private String enterpriseName;

    public User(int id, String username, String password, String fullName, String role,
                Integer enterpriseId, String enterpriseName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.enterpriseId = enterpriseId;
        this.enterpriseName = enterpriseName;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public Integer getEnterpriseId() { return enterpriseId; }
    public String getEnterpriseName() { return enterpriseName; }
}
