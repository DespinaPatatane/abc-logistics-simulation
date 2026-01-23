// File: Truck.java
package simulation;

public class Truck {
    private final String id;
    private final int capacity;
    private String location;
    private int load = 0;

    public Truck(String id, int capacity, String location) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        if (location == null || location.isBlank()) throw new IllegalArgumentException("location is required");
        this.id = id;
        this.capacity = capacity;
        this.location = location;
    }

    public String getId() { return id; }
    public int getCapacity() { return capacity; }
    public String getLocation() { return location; }
    public int getLoad() { return load; }

    public int remaining() { return capacity - load; }

    public boolean loadProduct(Product p) {
        if (p.getVolume() <= remaining()) {
            load += p.getVolume();
            return true;
        }
        return false;
    }

    public void unloadProduct(Product p) {
        load -= p.getVolume();
        if (load < 0) load = 0;
    }

    public void moveTo(String city) {
        location = city;
    }
}
