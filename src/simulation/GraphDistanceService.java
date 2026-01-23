package simulation;

public class GraphDistanceService {

    private final DijkstraRouter router;

    public GraphDistanceService(DijkstraRouter router) {
        this.router = router;
    }

    public int km(String from, String to) {
        int d = router.shortestKm(from, to);
        if (d == Integer.MAX_VALUE) {
            throw new IllegalStateException("No route between " + from + " and " + to);
        }
        return d;
    }
}
