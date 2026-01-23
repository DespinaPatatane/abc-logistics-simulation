package simulation;

import java.util.List;
import java.util.Random;

public class FleetManager {
    private final List<Truck> trucks;
    private final List<Warehouse> warehouses;
    private final GraphDistanceService distance;
    private final SchedulingPolicy policy;
    private final Random rand;

    public FleetManager(List<Truck> trucks,
                        List<Warehouse> warehouses,
                        GraphDistanceService distance,
                        SchedulingPolicy policy,
                        Random rand) {
        this.trucks = trucks;
        this.warehouses = warehouses;
        this.distance = distance;
        this.policy = policy;
        this.rand = rand;
    }

    public String policyName() {
        return policy.name();
    }

    public void pickupFromProducer(Customer producer, Product p, Simulation sim) {
        Warehouse w = selectWarehouseFor(p);
        if (w == null) return;

        Truck t = policy.selectTruck(trucks, p);
        if (t == null) return;

        // truck -> producer (empty)
        sim.addTrip(distance.km(t.getLocation(), producer.getCity()), 0);
        t.moveTo(producer.getCity());

        if (!t.loadProduct(p)) return;

        // producer -> warehouse (loaded)
        int legKm = distance.km(producer.getCity(), w.getName());
        sim.addTrip(legKm, p.getVolume());
        t.moveTo(w.getName());

        t.unloadProduct(p);
        w.store(p);

        sim.addRevenue(p.getVolume(), legKm);
    }

    public void deliverToConsumer(Customer consumer, Product p, Simulation sim) {
        Warehouse w = selectWarehouseWithStock(p);
        if (w == null) return;

        Truck t = policy.selectTruck(trucks, p);
        if (t == null) return;

        // truck -> warehouse (empty)
        sim.addTrip(distance.km(t.getLocation(), w.getName()), 0);
        t.moveTo(w.getName());

        if (!w.retrieve(p)) return;

        if (!t.loadProduct(p)) {
            w.store(p); // rollback
            return;
        }

        // warehouse -> consumer (loaded)
        int legKm = distance.km(w.getName(), consumer.getCity());
        sim.addTrip(legKm, p.getVolume());
        t.moveTo(consumer.getCity());

        t.unloadProduct(p);

        sim.addRevenue(p.getVolume(), legKm);
    }

    private Warehouse selectWarehouseFor(Product p) {
        for (int tries = 0; tries < warehouses.size(); tries++) {
            Warehouse w = warehouses.get(rand.nextInt(warehouses.size()));
            if (w.canStore(p)) return w;
        }
        for (Warehouse w : warehouses) if (w.canStore(p)) return w;
        return null;
    }

    private Warehouse selectWarehouseWithStock(Product p) {
        for (int tries = 0; tries < warehouses.size(); tries++) {
            Warehouse w = warehouses.get(rand.nextInt(warehouses.size()));
            if (w.hasStock(p)) return w;
        }
        for (Warehouse w : warehouses) if (w.hasStock(p)) return w;
        return null;
    }
}
