package ca.hccis.travelBudgetPlanner.controller;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import ca.hccis.travelBudgetPlanner.insights.model.DestinationInsights;
import ca.hccis.travelBudgetPlanner.insights.service.DestinationInsightsService;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Assignment 4 - the "Destination Insights" main menu item. The user picks (or types) a destination and the
 * application calls external web APIs from Java and shows the weather, country facts and exchange rate.
 * If the destination matches saved trips, their totals are also shown in the destination's currency.
 *
 * @author Peter Logan
 * @since 2026-11-26
 */
@Controller
public class InsightsController {

    private final DestinationInsightsService insightsService;
    private final TripRepository tripRepository;
    private final String homeCurrency;

    public InsightsController(DestinationInsightsService insightsService, TripRepository tripRepository,
                              @Value("${app.insights.home-currency:CAD}") String homeCurrency) {
        this.insightsService = insightsService;
        this.tripRepository = tripRepository;
        this.homeCurrency = homeCurrency;
    }

    /**
     * Shows the destination form and, when a city is given, the insights for it.
     *
     * @param city destination to look up (optional)
     * @param model Spring model passed to the view
     * @return the insights view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/insights")
    public String insights(@RequestParam(required = false) String city, Model model) {
        Set<String> destinations = new LinkedHashSet<>();
        for (Trip trip : tripRepository.findAll()) {
            destinations.add(trip.getDestinationName());
        }
        model.addAttribute("destinations", destinations);
        model.addAttribute("homeCurrency", homeCurrency);
        model.addAttribute("city", city == null ? "" : city);

        if (city != null && !city.isBlank()) {
            try {
                DestinationInsights insights = insightsService.lookup(city, homeCurrency);
                model.addAttribute("insights", insights);
                List<Trip> trips = tripRepository.findByDestinationNameContainingIgnoreCase(
                        DestinationInsightsService.cityPart(city));
                model.addAttribute("matchingTrips", trips);
            } catch (InsightsException e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        return "insights";
    }
}
