package ca.hccis.travelBudgetPlanner.controller;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.dao.TripDAO;
import ca.hccis.travelBudgetPlanner.model.Trip;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controller for the Trip CRUD operations (list, add, edit, delete).
 * Uses the JDBC TripDAO for the database and TripBO.validate for the input.
 * Delete is a POST (never a GET link) so a browser, a crawler or a prefetch can not delete data by accident.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripDAO tripDAO;

    public TripController(TripDAO tripDAO) {
        this.tripDAO = tripDAO;
    }

    /**
     * Shows the list of all trips.
     *
     * @param model Spring model passed to the view
     * @return the list view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping
    public String listTrips(Model model) {
        model.addAttribute("trips", tripDAO.findAll());
        return "trips/list";
    }

    /**
     * Shows the empty add form.
     *
     * @param model Spring model passed to the view
     * @return the form view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("trip", new Trip());
        model.addAttribute("isEdit", false);
        return "trips/tripForm";
    }

    /**
     * Processes the add form: validates, calculates the total cost with TripBO and saves.
     *
     * @param trip the trip bound from the form
     * @param result binding / validation errors
     * @param model Spring model passed to the view
     * @param redirect used to pass a message to the list page
     * @return redirect to the list on success, otherwise the form again with the errors
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @PostMapping("/add")
    public String addTrip(@ModelAttribute("trip") Trip trip, BindingResult result, Model model, RedirectAttributes redirect) {
        List<String> errors = TripBO.validate(trip);
        if (result.hasErrors() || !errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("isEdit", false);
            return "trips/tripForm";
        }
        if (tripDAO.findByTravelId(trip.getTravelId()).isPresent()) {
            model.addAttribute("errors", List.of("A trip with this Travel ID already exists"));
            model.addAttribute("isEdit", false);
            return "trips/tripForm";
        }
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        tripDAO.insert(trip);
        redirect.addFlashAttribute("message", "Trip " + trip.getTravelId() + " was added.");
        return "redirect:/trips";
    }

    /**
     * Shows the edit form filled with the trip's current data.
     *
     * @param id database id of the trip
     * @param model Spring model passed to the view
     * @param redirect used to pass a message to the list page
     * @return the form view name, or a redirect to the list if the trip no longer exists
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Optional<Trip> trip = tripDAO.findById(id);
        if (trip.isEmpty()) {
            redirect.addFlashAttribute("error", "That trip no longer exists.");
            return "redirect:/trips";
        }
        model.addAttribute("trip", trip.get());
        model.addAttribute("isEdit", true);
        return "trips/tripForm";
    }

    /**
     * Processes the edit form: validates, recalculates the total cost and saves.
     *
     * @param trip the trip bound from the form (the hidden id field identifies the row)
     * @param result binding / validation errors
     * @param model Spring model passed to the view
     * @param redirect used to pass a message to the list page
     * @return redirect to the list on success, otherwise the form again with the errors
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @PostMapping("/edit")
    public String updateTrip(@ModelAttribute("trip") Trip trip, BindingResult result, Model model, RedirectAttributes redirect) {
        List<String> errors = TripBO.validate(trip);
        if (result.hasErrors() || !errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("isEdit", true);
            return "trips/tripForm";
        }
        if (trip.getId() == null || tripDAO.findById(trip.getId()).isEmpty()) {
            redirect.addFlashAttribute("error", "That trip no longer exists.");
            return "redirect:/trips";
        }
        if (tripDAO.findByTravelId(trip.getTravelId())
                .filter(other -> !other.getId().equals(trip.getId())).isPresent()) {
            model.addAttribute("errors", List.of("Another trip already uses this Travel ID"));
            model.addAttribute("isEdit", true);
            return "trips/tripForm";
        }
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        tripDAO.update(trip);
        redirect.addFlashAttribute("message", "Trip " + trip.getTravelId() + " was updated.");
        return "redirect:/trips";
    }

    /**
     * Deletes a trip. POST only.
     *
     * @param id database id of the trip
     * @param redirect used to pass a message to the list page
     * @return redirect to the list
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @PostMapping("/delete/{id}")
    public String deleteTrip(@PathVariable Integer id, RedirectAttributes redirect) {
        if (tripDAO.findById(id).isPresent()) {
            tripDAO.deleteById(id);
            redirect.addFlashAttribute("message", "Trip deleted.");
        } else {
            redirect.addFlashAttribute("error", "That trip no longer exists.");
        }
        return "redirect:/trips";
    }
}
