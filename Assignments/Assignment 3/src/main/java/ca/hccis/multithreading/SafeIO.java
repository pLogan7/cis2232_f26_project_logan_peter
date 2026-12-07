package ca.hccis.multithreading;

/**
 * Thread-safe console output. Every method is synchronized on the class so that two
 * threads printing at the same time cannot interleave their lines.
 * <p>
 * (Named SafeIO rather than IO so it is never confused with java.lang.IO, which exists in newer JDKs.)
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class SafeIO {

    /** Thread-safe print to console (no new line). */
    public static synchronized void print(String message) {
        System.out.print(message);
    }

    /** Thread-safe println to console. */
    public static synchronized void println(String message) {
        System.out.println(message);
    }

    /** Thread-safe blank line. */
    public static synchronized void println() {
        System.out.println();
    }
}
