package ca.hccis.travelBudgetPlanner.analytics;

import java.util.List;

/**
 * Everything the page needs to draw one pie chart as SVG, plus the legend that goes next to it.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class PieChart {

    /** One slice: the SVG path, its colour and the legend text. */
    public static class Slice {
        private final String label;
        private final String path;
        private final String color;
        private final String valueText;
        private final String percentText;

        public Slice(String label, String path, String color, String valueText, String percentText) {
            this.label = label;
            this.path = path;
            this.color = color;
            this.valueText = valueText;
            this.percentText = percentText;
        }

        public String getLabel() { return label; }
        public String getPath() { return path; }
        public String getColor() { return color; }
        public String getValueText() { return valueText; }
        public String getPercentText() { return percentText; }

        /** @return the small CSS style that colours the legend square */
        public String getSwatchStyle() { return "background:" + color; }

        /** @return the text shown when the mouse is over the slice */
        public String getTooltip() { return label + ": " + valueText + " (" + percentText + ")"; }
    }

    private final String title;
    private final String note;
    private final List<Slice> slices;

    public PieChart(String title, String note, List<Slice> slices) {
        this.title = title;
        this.note = note;
        this.slices = slices;
    }

    public String getTitle() { return title; }
    public String getNote() { return note; }
    public List<Slice> getSlices() { return slices; }

    /** @return true when there is nothing to draw */
    public boolean isEmpty() { return slices.isEmpty(); }
}
