// File: Warehouse.java
package simulation;

public class Warehouse {
    private final String name;
    private final int shortTermCapacity;
    private final int longTermCapacity;

    private int shortTermUsed = 0;
    private int longTermUsed = 0;

    public Warehouse(String name, int shortTermCapacity, int longTermCapacity) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        if (shortTermCapacity < 0 || longTermCapacity < 0) throw new IllegalArgumentException("capacities must be >= 0");
        this.name = name;
        this.shortTermCapacity = shortTermCapacity;
        this.longTermCapacity = longTermCapacity;
    }

    public String getName() { return name; }

    public boolean canStore(Product p) {
        if (p.isShortTerm()) return shortTermUsed + p.getVolume() <= shortTermCapacity;
        return longTermUsed + p.getVolume() <= longTermCapacity;
    }

    public boolean hasStock(Product p) {
        if (p.isShortTerm()) return shortTermUsed >= p.getVolume();
        return longTermUsed >= p.getVolume();
    }

    public boolean store(Product p) {
        if (!canStore(p)) return false;
        if (p.isShortTerm()) shortTermUsed += p.getVolume();
        else longTermUsed += p.getVolume();
        return true;
    }

    public boolean retrieve(Product p) {
        if (!hasStock(p)) return false;
        if (p.isShortTerm()) shortTermUsed -= p.getVolume();
        else longTermUsed -= p.getVolume();
        return true;
    }

    @Override
    public String toString() {
        return "Warehouse{" + name +
                ", shortUsed=" + shortTermUsed + "/" + shortTermCapacity +
                ", longUsed=" + longTermUsed + "/" + longTermCapacity +
                "}";
    }
}
