package ca.hccis.multithreading;

/**
 * The accumulators shared by the console thread and the dialog thread: how many trips have been
 * entered and the combined cost of all of them.
 * <p>
 * Every method is synchronized so the two threads always see a consistent value. (The original
 * version only synchronized the updates, so a thread reading the totals while the other thread was
 * updating them could see a half-updated pair of values.)
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class TripAccumulator {

    private static int totalTripEntries = 0;
    private static double totalCombinedCost = 0.00;

    /**
     * Records one more trip.
     *
     * @param cost the total cost of the trip being recorded
     * @return the number of this trip (1 for the first trip entered by either thread, 2 for the next ...)
     */
    public static synchronized int record(double cost) {
        totalTripEntries++;
        totalCombinedCost += cost;
        return totalTripEntries;
    }

    /** @return the number of trips entered so far by both threads */
    public static synchronized int getTotalTripEntries() {
        return totalTripEntries;
    }

    /** @return the combined cost of all trips entered so far by both threads */
    public static synchronized double getTotalCombinedCost() {
        return totalCombinedCost;
    }

    /** @return both accumulators read together so the pair is consistent */
    public static synchronized String summary() {
        return "Total entries: " + totalTripEntries + ", total cost: $" + String.format("%.2f", totalCombinedCost);
    }
}
