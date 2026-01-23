package simulation;

public class SimulationResult {
    public final String policyName;
    public final int trips;
    public final int volume;
    public final double profit;

    public SimulationResult(String policyName, int trips, int volume, double profit) {
        this.policyName = policyName;
        this.trips = trips;
        this.volume = volume;
        this.profit = profit;
    }
}
