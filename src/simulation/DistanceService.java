// File: DistanceService.java
package simulation;

import java.util.Map;

public class DistanceService {
    private final Map<String, Integer> distances; // key "A-B" (symmetric can be stored too)

    public DistanceService(Map<String, Integer> distances) {
        this.distances = distances;
    }

    public int km(String from, String to) {
        if (from.equals(to)) return 0;
        Integer d = distances.get(from + "-" + to);
        if (d == null) d = distances.get(to + "-" + from);
        if (d == null) throw new IllegalArgumentException("Missing distance: " + from + " <-> " + to);
        return d;
    }
}
