package simulation;

import java.util.*;

public class RoadGraph {

    public static class Edge {
        public final String to;
        public final int km;

        public Edge(String to, int km) {
            this.to = to;
            this.km = km;
        }
    }

    private final Map<String, List<Edge>> adj = new HashMap<>();

    public void addNode(String city) {
        adj.computeIfAbsent(city, k -> new ArrayList<>());
    }

    public void addUndirectedEdge(String a, String b, int km) {
        if (km <= 0) throw new IllegalArgumentException("km must be > 0");
        addNode(a);
        addNode(b);
        adj.get(a).add(new Edge(b, km));
        adj.get(b).add(new Edge(a, km));
    }

    public List<Edge> neighbors(String city) {
        return adj.getOrDefault(city, List.of());
    }

    public Set<String> nodes() {
        return adj.keySet();
    }
}
