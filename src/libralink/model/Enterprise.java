package libralink.model;

/** A library or a distributor inside a network. */
public class Enterprise {

    public static final String LIBRARY = "Library";
    public static final String DISTRIBUTOR = "Distributor";

    private int id;
    private String name;
    private String type;
    private int networkId;
    private String networkName;

    public Enterprise(int id, String name, String type, int networkId, String networkName) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.networkId = networkId;
        this.networkName = networkName;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getNetworkId() { return networkId; }
    public String getNetworkName() { return networkName; }
}
