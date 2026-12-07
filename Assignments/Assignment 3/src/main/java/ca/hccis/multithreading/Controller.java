package ca.hccis.multithreading;

import ca.hccis.multithreading.threads.ConsoleTripThread;
import ca.hccis.multithreading.threads.DialogTripThread;

/**
 * Main controller for the multi-threaded Travel Budget Planner application.
 * Launches two separate threads:
 * <ul>
 *   <li>ConsoleTripThread (extends Thread): handles trip entry via the console</li>
 *   <li>DialogTripThread (implements Runnable): handles trip entry via JOptionPane dialogs</li>
 * </ul>
 * Both threads share the same accumulators (TripAccumulator) and write to the same file.
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class Controller {

    public static void main(String[] args) {
        SafeIO.println("========================================");
        SafeIO.println("   Travel Budget Planner - Multi-Thread");
        SafeIO.println("========================================");
        SafeIO.println();

        long start = System.currentTimeMillis();
        SafeIO.println("Application start time (ms): " + start);

        // Thread 1: console-based trip entry (extends Thread)
        ConsoleTripThread consoleThread = new ConsoleTripThread();
        consoleThread.start();

        // Thread 2: JOptionPane-based trip entry (implements Runnable)
        Thread dialogThread = new Thread(new DialogTripThread());
        dialogThread.start();

        // Wait for both threads to complete
        try {
            consoleThread.join();
            dialogThread.join();
        } catch (InterruptedException e) {
            SafeIO.println("[ERROR] Thread was interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        long end = System.currentTimeMillis();
        SafeIO.println();
        SafeIO.println("Application end time (ms): " + end);
        SafeIO.println("Duration: " + (end - start) + " ms");
        SafeIO.println();
        SafeIO.println("========================================");
        SafeIO.println("   Final Accumulator Summary");
        SafeIO.println("========================================");
        SafeIO.println("Total Trip Entries (both threads): " + TripAccumulator.getTotalTripEntries());
        SafeIO.println("Total Combined Cost: $" + String.format("%.2f", TripAccumulator.getTotalCombinedCost()));
        SafeIO.println("Report file: " + TripFileWriter.getFilePath());
        SafeIO.println("========================================");
    }
}
