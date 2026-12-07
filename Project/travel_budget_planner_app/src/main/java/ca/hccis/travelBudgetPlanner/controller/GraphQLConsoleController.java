package ca.hccis.travelBudgetPlanner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the built-in GraphQL page (<code>/graphql-console</code>).
 * Unlike GraphiQL (<code>/graphiql</code>), this page needs no files from the internet, so it still works on
 * school networks or with an ad blocker. It sends its queries to the same <code>/graphql</code> endpoint.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Controller
public class GraphQLConsoleController {

    /**
     * Maps /graphql-console to the Thymeleaf template of the same name.
     *
     * @return the template name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/graphql-console")
    public String console() {
        return "graphql-console";
    }
}
