package ca.hccis.travelBudgetPlanner.analytics;

import java.util.List;

/**
 * Everything the page needs to draw one horizontal bar chart as SVG. The numbers are already worked out (and written as
 * text with a dot as decimal point), so the Thymeleaf page only has to place them.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class BarChart {

    /** One bar: its label on the left, the coloured bar and the value text on its right. */
    public static class Bar {
        private final String label;
        private final String y;
        private final String textY;
        private final String width;
        private final String height;
        private final String valueX;
        private final String valueText;
        private final String color;

        public Bar(String label, String y, String textY, String width, String height, String valueX,
                   String valueText, String color) {
            this.label = label;
            this.y = y;
            this.textY = textY;
            this.width = width;
            this.height = height;
            this.valueX = valueX;
            this.valueText = valueText;
            this.color = color;
        }

        public String getLabel() { return label; }
        public String getY() { return y; }
        public String getTextY() { return textY; }
        public String getWidth() { return width; }
        public String getHeight() { return height; }
        public String getValueX() { return valueX; }
        public String getValueText() { return valueText; }
        public String getColor() { return color; }
    }

    private final String title;
    private final String note;
    private final List<Bar> bars;
    private final String viewBox;
    private final String labelX;
    private final String barX;

    public BarChart(String title, String note, List<Bar> bars, String viewBox, String labelX, String barX) {
        this.title = title;
        this.note = note;
        this.bars = bars;
        this.viewBox = viewBox;
        this.labelX = labelX;
        this.barX = barX;
    }

    public String getTitle() { return title; }
    public String getNote() { return note; }
    public List<Bar> getBars() { return bars; }
    public String getViewBox() { return viewBox; }
    public String getLabelX() { return labelX; }
    public String getBarX() { return barX; }

    /** @return true when there is nothing to draw */
    public boolean isEmpty() { return bars.isEmpty(); }
}
