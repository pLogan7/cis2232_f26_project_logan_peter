package ca.hccis.travelBudgetPlanner.analytics;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the chart shapes: bar lengths and pie slices. They check the maths only; how the SVG looks is judged in the
 * browser.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class ChartFactoryTest {

    private List<ChartItem> items(Object... labelsAndValues) {
        List<ChartItem> items = new ArrayList<>();
        for (int i = 0; i < labelsAndValues.length; i += 2) {
            items.add(new ChartItem((String) labelsAndValues[i], ((Number) labelsAndValues[i + 1]).doubleValue()));
        }
        return items;
    }

    @Test
    void theLargestBarFillsTheWidthAndTheOthersAreInProportion() {
        BarChart chart = ChartFactory.bar("T", "n", items("A", 200, "B", 100), 10, "$", "", 2);

        assertEquals(ChartFactory.MAX_BAR_WIDTH, Double.parseDouble(chart.getBars().get(0).getWidth()), 0.1);
        assertEquals(ChartFactory.MAX_BAR_WIDTH / 2.0, Double.parseDouble(chart.getBars().get(1).getWidth()), 0.1);
    }

    @Test
    void barsAreStackedTopToBottomInTheOrderGiven() {
        BarChart chart = ChartFactory.bar("T", "n", items("A", 3, "B", 2, "C", 1), 10, "", "", 0);

        double y0 = Double.parseDouble(chart.getBars().get(0).getY());
        double y1 = Double.parseDouble(chart.getBars().get(1).getY());
        double y2 = Double.parseDouble(chart.getBars().get(2).getY());
        assertTrue(y0 < y1 && y1 < y2);
        assertEquals("A", chart.getBars().get(0).getLabel());
    }

    @Test
    void onlyTheFirstMaxBarsBarsAreDrawn() {
        List<ChartItem> many = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            many.add(new ChartItem("D" + i, 100 - i));
        }

        assertEquals(12, ChartFactory.bar("T", "n", many, 12, "", "", 0).getBars().size());
    }

    @Test
    void valueTextHasThePrefixSuffixAndThousandsSeparator() {
        assertEquals("$1,234.50", ChartFactory.formatValue(1234.5, "$", "", 2));
        assertEquals("12 trips", ChartFactory.formatValue(12, "", " trips", 0));
    }

    @Test
    void aBarChartWithNoItemsIsEmpty() {
        assertTrue(ChartFactory.bar("T", "n", new ArrayList<>(), 10, "$", "", 2).isEmpty());
        assertTrue(ChartFactory.bar("T", "n", null, 10, "$", "", 2).isEmpty());
    }

    @Test
    void aZeroValueBarHasNoLength() {
        BarChart chart = ChartFactory.bar("T", "n", items("A", 10, "B", 0), 10, "", "", 0);

        assertEquals(0.0, Double.parseDouble(chart.getBars().get(1).getWidth()), 0.001);
    }

    @Test
    void everyBarFitsInsideTheViewBox() {
        BarChart chart = ChartFactory.bar("T", "n", items("A", 5, "B", 4, "C", 3), 10, "$", "", 2);

        String[] box = chart.getViewBox().split(" ");
        double height = Double.parseDouble(box[3]);
        for (BarChart.Bar bar : chart.getBars()) {
            assertTrue(Double.parseDouble(bar.getY()) + Double.parseDouble(bar.getHeight()) <= height);
        }
    }

    @Test
    void pieSlicesShowTheirShareOfTheTotal() {
        PieChart chart = ChartFactory.pie("T", "n", items("A", 75, "B", 25), "", "", 0);

        assertEquals(2, chart.getSlices().size());
        assertEquals("75.0%", chart.getSlices().get(0).getPercentText());
        assertEquals("25.0%", chart.getSlices().get(1).getPercentText());
    }

    @Test
    void aSliceOverHalfThePieUsesTheLargeArcFlag() {
        PieChart chart = ChartFactory.pie("T", "n", items("A", 75, "B", 25), "", "", 0);

        assertTrue(chart.getSlices().get(0).getPath().contains(" 0 1 1 "), chart.getSlices().get(0).getPath());
        assertTrue(chart.getSlices().get(1).getPath().contains(" 0 0 1 "), chart.getSlices().get(1).getPath());
    }

    @Test
    void aZeroValueGetsNoSlice() {
        PieChart chart = ChartFactory.pie("T", "n", items("A", 10, "B", 0, "C", 10), "", "", 0);

        assertEquals(2, chart.getSlices().size());
        assertEquals("C", chart.getSlices().get(1).getLabel());
    }

    @Test
    void aSingleSliceIsTheWholeCircle() {
        PieChart chart = ChartFactory.pie("T", "n", items("A", 10, "B", 0), "", "", 0);

        assertEquals(1, chart.getSlices().size());
        assertEquals("100.0%", chart.getSlices().get(0).getPercentText());
        // a full circle is two half circle arcs
        String path = chart.getSlices().get(0).getPath();
        assertEquals(2, path.split(" A ", -1).length - 1, path);
    }

    @Test
    void aPieWhereEveryValueIsZeroIsEmpty() {
        assertTrue(ChartFactory.pie("T", "n", items("A", 0, "B", 0), "", "", 0).isEmpty());
        assertTrue(ChartFactory.pie("T", "n", null, "", "", 0).isEmpty());
    }

    @Test
    void neighbouringSlicesHaveDifferentColours() {
        PieChart chart = ChartFactory.pie("T", "n", items("A", 1, "B", 1, "C", 1, "D", 1), "", "", 0);

        for (int i = 1; i < chart.getSlices().size(); i++) {
            assertFalse(chart.getSlices().get(i).getColor().equals(chart.getSlices().get(i - 1).getColor()));
        }
    }

    @Test
    void theLegendTextAndTheTooltipSayTheSameThing() {
        PieChart chart = ChartFactory.pie("T", "n", items("Flights", 50, "Hotels", 50), "$", "", 2);

        assertEquals("Flights: $50.00 (50.0%)", chart.getSlices().get(0).getTooltip());
    }
}
