// File: Product.java
package simulation;

public class Product {
    private final String id;
    private final int volume;
    private final boolean shortTerm;

    public Product(String id, int volume, boolean shortTerm) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        if (volume <= 0) throw new IllegalArgumentException("volume must be > 0");
        this.id = id;
        this.volume = volume;
        this.shortTerm = shortTerm;
    }

    public String getId() { return id; }
    public int getVolume() { return volume; }
    public boolean isShortTerm() { return shortTerm; }
}
