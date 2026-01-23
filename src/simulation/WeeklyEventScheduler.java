package simulation;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class WeeklyEventScheduler {
    private final Random rand;
    private final Map<String, int[]> weeklyHours = new HashMap<>();

    public WeeklyEventScheduler(Random rand) {
        this.rand = rand;
    }

    public void init(Customer c) {
        weeklyHours.put(c.getName(), new int[]{rand.nextInt(168), rand.nextInt(168)});
    }

    public boolean shouldFire(Customer c, int hourIndexFromStart) {
        int[] hs = weeklyHours.get(c.getName());
        int weekHour = hourIndexFromStart % 168;
        return weekHour == hs[0] || weekHour == hs[1];
    }

    public boolean isEndOfWeek(int hourIndexFromStart) {
        return hourIndexFromStart > 0 && hourIndexFromStart % 168 == 0;
    }

    public void resampleNextWeek(Customer c) {
        weeklyHours.put(c.getName(), new int[]{rand.nextInt(168), rand.nextInt(168)});
    }
}
