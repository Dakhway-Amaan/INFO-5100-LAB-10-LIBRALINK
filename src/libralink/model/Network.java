package libralink.model;

/** A city network that groups enterprises, e.g. "Boston". */
public class Network {

    private int id;
    private String name;
    private String city;

    public Network(int id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
}
