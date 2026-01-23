package simulation;

import java.util.List;

public interface SchedulingPolicy {
    Truck selectTruck(List<Truck> trucks, Product p);
    String name();
}
