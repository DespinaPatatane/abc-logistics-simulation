package simulation;

import java.util.*;

public class Simulation {

    private static final long SEED = 42L;

    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Truck> trucks = new ArrayList<>();

    private FleetManager manager;
    private WeeklyEventScheduler scheduler;

    private Random rand = new Random(SEED);

    // KPIs
    private int totalTrips = 0;
    private int totalVolume = 0;
    private double totalProfit = 0;

    private int monthlyTrips = 0;
    private int monthlyVolume = 0;
    private double monthlyProfit = 0;

    // COST: 10€/100km
    public void addTrip(int distanceKm, int volumeMoved) {
        totalTrips++;
        totalVolume += volumeMoved;
        monthlyTrips++;
        monthlyVolume += volumeMoved;

        double cost = 10.0 * (distanceKm / 100.0);
        totalProfit -= cost;
        monthlyProfit -= cost;
    }

    // REVENUE: 10€/unit/100km
    public void addRevenue(int volume, int distanceKm) {
        double revenue = (volume * 10.0) * (distanceKm / 100.0);
        totalProfit += revenue;
        monthlyProfit += revenue;
    }

    // ----------------- SETUP with graph + dijkstra -----------------
    public void setupWithPolicy(SchedulingPolicy policy) {

        warehouses.add(new Warehouse("Thessaloniki", 1000, 8000));
        warehouses.add(new Warehouse("Athens", 2000, 15000));
        warehouses.add(new Warehouse("Larisa", 500, 5000));
        warehouses.add(new Warehouse("Volos", 1000, 3000));
        warehouses.add(new Warehouse("Kozani", 2000, 8000));

        String[] cities = {"Ioannina","Kastoria","Thessaloniki","Kavala","Larisa",
                "Kozani","Veria","Serres","Xanthi","Volos","Florina","Kilkis",
                "Drama","Alexandroupoli","Thiva","Athens","Agrinio","Halkida","Lamia","Trikala"};

        // customers
        for (String city : cities) {
            int numCustomers = 2 + rand.nextInt(7);
            for (int i = 1; i <= numCustomers; i++) {
                boolean producer = rand.nextBoolean();
                boolean shortTerm = rand.nextBoolean();
                customers.add(new Customer(city + "_C" + i, city, producer, shortTerm));
            }
        }

        // fleet
        for (int i = 1; i <= 25; i++) trucks.add(new Truck("SmallTruck" + i, 10, "Athens"));
        for (int i = 1; i <= 20; i++) trucks.add(new Truck("MediumTruck" + i, 23, "Athens"));
        for (int i = 1; i <= 10; i++) trucks.add(new Truck("LargeTruck" + i, 45, "Athens"));

        // ROAD GRAPH
        RoadGraph g = new RoadGraph();
        for (String c : cities) g.addNode(c);
        for (Warehouse w : warehouses) g.addNode(w.getName());

        // edges (example “realistic-ish”)
        g.addUndirectedEdge("Thessaloniki", "Kilkis", 55);
        g.addUndirectedEdge("Thessaloniki", "Serres", 80);
        g.addUndirectedEdge("Thessaloniki", "Kavala", 160);
        g.addUndirectedEdge("Thessaloniki", "Veria", 75);
        g.addUndirectedEdge("Thessaloniki", "Kozani", 140);

        g.addUndirectedEdge("Kozani", "Florina", 70);
        g.addUndirectedEdge("Kozani", "Kastoria", 110);
        g.addUndirectedEdge("Kastoria", "Ioannina", 210);

        g.addUndirectedEdge("Larisa", "Thessaloniki", 150);
        g.addUndirectedEdge("Larisa", "Trikala", 70);
        g.addUndirectedEdge("Larisa", "Volos", 60);

        g.addUndirectedEdge("Drama", "Kavala", 45);
        g.addUndirectedEdge("Drama", "Serres", 100);

        g.addUndirectedEdge("Xanthi", "Kavala", 55);
        g.addUndirectedEdge("Alexandroupoli", "Xanthi", 130);

        g.addUndirectedEdge("Lamia", "Larisa", 150);
        g.addUndirectedEdge("Lamia", "Thiva", 140);
        g.addUndirectedEdge("Thiva", "Athens", 90);
        g.addUndirectedEdge("Halkida", "Athens", 80);
        g.addUndirectedEdge("Agrinio", "Lamia", 150);

        GraphDistanceService ds = new GraphDistanceService(new DijkstraRouter(g));
        manager = new FleetManager(trucks, warehouses, ds, policy, rand);

        scheduler = new WeeklyEventScheduler(rand);
        for (Customer c : customers) scheduler.init(c);
    }

    // ----------------- RUN -----------------
    public void runSixMonths() {
        final int hours = 24 * 30 * 6;

        for (int h = 1; h <= hours; h++) {

            for (Customer c : customers) {
                if (scheduler.shouldFire(c, h)) {
                    Product p = new Product("P" + h + "_" + c.getName(), 5 + rand.nextInt(6), c.isShortTerm());

                    // If a route is missing (graph disconnected), skip event
                    try {
                        if (c.isProducer()) manager.pickupFromProducer(c, p, this);
                        else manager.deliverToConsumer(c, p, this);
                    } catch (RuntimeException ignored) { }
                }
            }

            if (scheduler.isEndOfWeek(h)) {
                for (Customer c : customers) scheduler.resampleNextWeek(c);
            }

            if (h % (24 * 30) == 0) {
                int month = h / (24 * 30);
                System.out.println("Month " + month + " Summary (" + manager.policyName() + "):");
                System.out.println("  Trips: " + monthlyTrips);
                System.out.println("  Volume moved: " + monthlyVolume);
                System.out.println("  Profit: " + String.format("%.2f", monthlyProfit) + " Euros");
                System.out.println("-----------------------------------");

                monthlyTrips = 0;
                monthlyVolume = 0;
                monthlyProfit = 0;
            }
        }

        System.out.println("FINAL SUMMARY (6 months) (" + manager.policyName() + "):");
        System.out.println("Total trips: " + totalTrips);
        System.out.println("Total volume moved: " + totalVolume);
        System.out.println("Total profit: " + String.format("%.2f", totalProfit) + " Euros");
    }

    public SimulationResult runWithPolicy(SchedulingPolicy policy) {
        rand = new Random(SEED);

        warehouses.clear();
        customers.clear();
        trucks.clear();

        totalTrips = 0;
        totalVolume = 0;
        totalProfit = 0;
        monthlyTrips = 0;
        monthlyVolume = 0;
        monthlyProfit = 0;

        setupWithPolicy(policy);
        runSixMonths();

        return new SimulationResult(policy.name(), totalTrips, totalVolume, totalProfit);
    }

    public void runAllPolicies() {
        SchedulingPolicy[] policies = {
                new PolicyA_FirstFit(),
                new PolicyB_BestFit()
        };

        SimulationResult[] results = new SimulationResult[policies.length];

        for (int i = 0; i < policies.length; i++) {
            System.out.println();
            System.out.println("===================================");
            System.out.println("Running simulation with " + policies[i].name());
            System.out.println("===================================");
            System.out.println();

            results[i] = runWithPolicy(policies[i]);
        }

        System.out.println();
        System.out.println("========= POLICY COMPARISON =========");
        System.out.printf("%-20s %-10s %-10s %-12s%n", "Policy", "Trips", "Volume", "Profit (€)");
        for (SimulationResult r : results) {
            System.out.printf("%-20s %-10d %-10d %-12.2f%n", r.policyName, r.trips, r.volume, r.profit);
        }
    }

    // ----------------- MANUAL CONSOLE TESTS (no JUnit) -----------------
    private static void manualTests() {
        System.out.println("========= MANUAL TESTS =========");

        // Test Dijkstra shortest path
        RoadGraph g = new RoadGraph();
        g.addUndirectedEdge("A", "B", 5);
        g.addUndirectedEdge("B", "C", 7);
        g.addUndirectedEdge("A", "C", 20);
        DijkstraRouter router = new DijkstraRouter(g);
        System.out.println("Dijkstra A->C expected 12, got: " + router.shortestKm("A", "C"));

        // Test Warehouse capacity
        Warehouse w = new Warehouse("Athens", 10, 0);
        Product p1 = new Product("P1", 5, true);
        Product p2 = new Product("P2", 6, true);
        System.out.println("Warehouse store P1 expected true, got: " + w.store(p1));
        System.out.println("Warehouse store P2 expected false, got: " + w.store(p2));

        // Test Truck load/capacity
        Truck t = new Truck("T1", 10, "Athens");
        System.out.println("Truck load 6 expected true, got: " + t.loadProduct(new Product("PX", 6, true)));
        System.out.println("Truck load 6 again expected false, got: " + t.loadProduct(new Product("PY", 6, true)));
        t.moveTo("Larisa");
        System.out.println("Truck location expected Larisa, got: " + t.getLocation());

        System.out.println("======= END MANUAL TESTS =======");
        System.out.println();
    }

    public static void main(String[] args) {
        manualTests();

        Simulation sim = new Simulation();
        sim.runAllPolicies();
    }
}
