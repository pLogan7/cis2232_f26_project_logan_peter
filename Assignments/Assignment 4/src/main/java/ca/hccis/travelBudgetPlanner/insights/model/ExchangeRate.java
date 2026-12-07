package ca.hccis.travelBudgetPlanner.insights.model;

/**
 * An exchange rate from the Frankfurter API: 1 base = rate target.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class ExchangeRate {

    private String base;
    private String target;
    private double rate;
    private String date;

    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
