package simulation;

import java.util.List;

public class PolicyA_FirstFit implements SchedulingPolicy {
    @Override
    public Truck selectTruck(List<Truck> trucks, Product p) {
        for (Truck t : trucks) {
            if (t.getCapacity() - t.getLoad() >= p.getVolume()) return t;
        }
        return null;
    }

    @Override
    public String name() {
        return "PolicyA_FirstFit";
    }
}
