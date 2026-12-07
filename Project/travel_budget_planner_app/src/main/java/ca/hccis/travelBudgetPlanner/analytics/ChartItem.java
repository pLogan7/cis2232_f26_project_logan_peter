package ca.hccis.travelBudgetPlanner.analytics;

/**
 * One label and one number: a bar in a bar chart or a slice in a pie chart.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class ChartItem {

    private final String label;
    private final double value;

    public ChartItem(String label, double value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }

    public double getValue() { return value; }
}
