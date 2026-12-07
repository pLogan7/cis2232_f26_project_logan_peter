package ca.hccis.travelBudgetPlanner.insights;

/**
 * Thrown when a destination lookup can not be completed (network problem, bad status code,
 * unexpected JSON, or the place does not exist).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class InsightsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InsightsException(String message) {
        super(message);
    }

    public InsightsException(String message, Throwable cause) {
        super(message, cause);
    }
}
