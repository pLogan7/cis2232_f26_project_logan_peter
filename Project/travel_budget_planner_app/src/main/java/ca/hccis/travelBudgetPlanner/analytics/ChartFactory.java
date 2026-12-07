package ca.hccis.travelBudgetPlanner.analytics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns a list of {@link ChartItem}s into the shapes of an SVG chart (bar positions, pie slice paths). The drawing
 * itself is done by the browser from plain SVG, so the page needs no JavaScript library and no internet connection.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public final class ChartFactory {

    /** Bar chart layout (SVG units). */
    static final int WIDTH = 760;
    static final int LABEL_END_X = 200;
    static final int BAR_X = 210;
    static final int MAX_BAR_WIDTH = 410;
    static final int ROW_HEIGHT = 30;
    static final int BAR_HEIGHT = 20;
    static final int TOP = 10;

    /** Pie chart layout (SVG units): a 320 x 320 box with the circle in the middle. */
    static final double CENTER = 160;
    static final double RADIUS = 140;

    static final String BAR_COLOR = "#00897b";

    /** Slice colours: teal first, then colours that are easy to tell apart. */
    static final String[] PIE_COLORS = {"#00897b", "#f9a825", "#5c6bc0", "#e64a19", "#8d6e63", "#26a69a", "#7cb342"};

    private ChartFactory() {
    }

    private static String num(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String point(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /**
     * Formats a chart value, for example $1,234.50 or 12 trips.
     *
     * @param value    the number
     * @param prefix   text before the number ("$" or "")
     * @param suffix   text after the number ("" or " trips")
     * @param decimals digits after the decimal point
     * @return the formatted text
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static String formatValue(double value, String prefix, String suffix, int decimals) {
        return prefix + String.format(Locale.US, "%,." + decimals + "f", value) + suffix;
    }

    /**
     * Builds a horizontal bar chart. The longest bar fills the available width and the other bars are drawn in
     * proportion to it.
     *
     * @param title    heading of the chart
     * @param note     small explanation under the heading
     * @param items    the values, already in the order they should be shown (top to bottom)
     * @param maxBars  show at most this many bars
     * @param prefix   text before every value ("$")
     * @param suffix   text after every value
     * @param decimals digits after the decimal point in the value text
     * @return the chart; its {@code isEmpty()} is true when there is nothing to show
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static BarChart bar(String title, String note, List<ChartItem> items, int maxBars,
                               String prefix, String suffix, int decimals) {
        List<ChartItem> shown = new ArrayList<>();
        if (items != null) {
            for (ChartItem item : items) {
                if (shown.size() < maxBars) {
                    shown.add(item);
                }
            }
        }
        double max = 0;
        for (ChartItem item : shown) {
            max = Math.max(max, item.getValue());
        }
        List<BarChart.Bar> bars = new ArrayList<>();
        for (int i = 0; i < shown.size(); i++) {
            ChartItem item = shown.get(i);
            double width = max > 0 && item.getValue() > 0 ? Math.max(2.0, item.getValue() / max * MAX_BAR_WIDTH) : 0.0;
            double y = TOP + i * (double) ROW_HEIGHT;
            bars.add(new BarChart.Bar(item.getLabel(), num(y), num(y + BAR_HEIGHT / 2.0 + 1), num(width),
                    num(BAR_HEIGHT), num(BAR_X + width + 8), formatValue(item.getValue(), prefix, suffix, decimals),
                    BAR_COLOR));
        }
        int height = TOP * 2 + shown.size() * ROW_HEIGHT;
        return new BarChart(title, note, bars, "0 0 " + WIDTH + " " + height, String.valueOf(LABEL_END_X),
                String.valueOf(BAR_X));
    }

    /**
     * Builds a pie chart. Each item becomes a slice in proportion to its share of the total, starting at 12 o'clock
     * and going clockwise. Items with a value of 0 get no slice.
     *
     * @param title    heading of the chart
     * @param note     small explanation under the heading
     * @param items    the values
     * @param prefix   text before every value ("$")
     * @param suffix   text after every value (" trips")
     * @param decimals digits after the decimal point in the value text
     * @return the chart; its {@code isEmpty()} is true when every value is 0
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static PieChart pie(String title, String note, List<ChartItem> items, String prefix, String suffix,
                               int decimals) {
        double total = 0;
        if (items != null) {
            for (ChartItem item : items) {
                total += Math.max(0, item.getValue());
            }
        }
        List<PieChart.Slice> slices = new ArrayList<>();
        if (total > 0) {
            double start = -Math.PI / 2;
            int colorIndex = 0;
            for (ChartItem item : items) {
                if (item.getValue() <= 0) {
                    continue;
                }
                double fraction = item.getValue() / total;
                double sweep = fraction * 2 * Math.PI;
                String path = fraction >= 0.9999 ? fullCircle() : wedge(start, sweep);
                start += sweep;
                slices.add(new PieChart.Slice(item.getLabel(), path, PIE_COLORS[colorIndex % PIE_COLORS.length],
                        formatValue(item.getValue(), prefix, suffix, decimals),
                        String.format(Locale.US, "%.1f%%", fraction * 100)));
                colorIndex++;
            }
        }
        return new PieChart(title, note, slices);
    }

    /** A slice from the centre out to the edge: line to the start point, arc to the end point, line back. */
    private static String wedge(double start, double sweep) {
        double x1 = CENTER + RADIUS * Math.cos(start);
        double y1 = CENTER + RADIUS * Math.sin(start);
        double x2 = CENTER + RADIUS * Math.cos(start + sweep);
        double y2 = CENTER + RADIUS * Math.sin(start + sweep);
        int largeArc = sweep > Math.PI ? 1 : 0;
        return "M " + point(CENTER) + " " + point(CENTER)
                + " L " + point(x1) + " " + point(y1)
                + " A " + point(RADIUS) + " " + point(RADIUS) + " 0 " + largeArc + " 1 " + point(x2) + " " + point(y2)
                + " Z";
    }

    /** One slice that is the whole pie: an arc can not start and end at the same point, so draw two half circles. */
    private static String fullCircle() {
        return "M " + point(CENTER) + " " + point(CENTER - RADIUS)
                + " A " + point(RADIUS) + " " + point(RADIUS) + " 0 1 1 " + point(CENTER) + " " + point(CENTER + RADIUS)
                + " A " + point(RADIUS) + " " + point(RADIUS) + " 0 1 1 " + point(CENTER) + " " + point(CENTER - RADIUS)
                + " Z";
    }
}
