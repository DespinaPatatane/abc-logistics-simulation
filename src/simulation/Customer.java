// File: Customer.java
package simulation;

public class Customer {
    private final String name;
    private final String city;
    private final boolean producer;
    private final boolean shortTerm;

    public Customer(String name, String city, boolean producer, boolean shortTerm) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        if (city == null || city.isBlank()) throw new IllegalArgumentException("city is required");
        this.name = name;
        this.city = city;
        this.producer = producer;
        this.shortTerm = shortTerm;
    }

    public String getName() { return name; }
    public String getCity() { return city; }
    public boolean isProducer() { return producer; }
    public boolean isShortTerm() { return shortTerm; }
}
