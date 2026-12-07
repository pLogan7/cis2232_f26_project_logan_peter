package ca.hccis.travelBudgetPlanner.insights.client;

/**
 * Something that can download JSON text from a URL. An interface so the service can be unit tested
 * with a fake (no internet needed) while the real application uses {@link HttpJsonFetcher}.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@FunctionalInterface
public interface JsonFetcher {

    /**
     * Downloads the text at the URL.
     *
     * @param url the full URL including the query string
     * @return the response body (JSON text)
     * @throws ca.hccis.travelBudgetPlanner.insights.InsightsException when the call fails or the status is not 200
     */
    String fetch(String url);
}
