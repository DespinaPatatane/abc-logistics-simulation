package simulation;

import java.util.*;

public class DijkstraRouter {

    private final RoadGraph graph;

    public DijkstraRouter(RoadGraph graph) {
        this.graph = graph;
    }

    public int shortestKm(String source, String target) {
        if (source.equals(target)) return 0;
        if (!graph.nodes().contains(source) || !graph.nodes().contains(target)) {
            throw new IllegalArgumentException("Unknown node: " + source + " or " + target);
        }

        Map<String, Integer> dist = new HashMap<>();
        for (String n : graph.nodes()) dist.put(n, Integer.MAX_VALUE);
        dist.put(source, 0);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingInt(nd -> nd.dist));
        pq.add(new NodeDist(source, 0));

        while (!pq.isEmpty()) {
            NodeDist cur = pq.poll();
            if (cur.dist != dist.get(cur.node)) continue; // stale
            if (cur.node.equals(target)) return cur.dist;

            for (RoadGraph.Edge e : graph.neighbors(cur.node)) {
                int nd = cur.dist + e.km;
                if (nd < dist.get(e.to)) {
                    dist.put(e.to, nd);
                    pq.add(new NodeDist(e.to, nd));
                }
            }
        }

        return Integer.MAX_VALUE; // disconnected
    }

    private static class NodeDist {
        final String node;
        final int dist;
        NodeDist(String node, int dist) { this.node = node; this.dist = dist; }
    }
}
