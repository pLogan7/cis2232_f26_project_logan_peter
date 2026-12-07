package ca.hccis.travelBudgetPlanner.rest;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns a database failure inside the Trip REST service into a clean HTTP 500 response with a small JSON body,
 * instead of a long error page. It only handles {@link DataAccessException}, so the 400 / 404 / 409 answers and the
 * security 401 / 403 answers are not touched.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@RestControllerAdvice(assignableTypes = TripService.class)
public class ApiExceptionHandler {

    /**
     * Handles a database problem (database stopped, connection lost ...).
     *
     * @param ex the database exception
     * @return 500 with {"status":500,"message":"..."}; the technical details are NOT sent to the client
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> handleDatabaseProblem(DataAccessException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("message", "The database is not available right now. Please try again later.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
