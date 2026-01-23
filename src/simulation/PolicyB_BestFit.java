package simulation;

import java.util.List;

public class PolicyB_BestFit implements SchedulingPolicy {
    @Override
    public Truck selectTruck(List<Truck> trucks, Product p) {
        Truck best = null;
        int bestWaste = Integer.MAX_VALUE;

        for (Truck t : trucks) {
            int remaining = t.getCapacity() - t.getLoad();
            if (remaining >= p.getVolume()) {
                int waste = remaining - p.getVolume();
                if (waste < bestWaste) {
                    bestWaste = waste;
                    best = t;
                }
            }
        }
        return best;
    }

    @Override
    public String name() {
        return "PolicyB_BestFit";
    }
}
