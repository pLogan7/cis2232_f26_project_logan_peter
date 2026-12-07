# Console client that calls the Trip REST service (Sprint 4)

A small console application that uses `java.net.http.HttpClient` and Gson to call the REST service of the
Travel Budget Planner web application.

## Run it
1. Start MySQL (XAMPP), run `createDatabase.sql`, then start the web application (`TravelBudgetPlannerApplication`).
2. Open this folder in IntelliJ (it is its own Maven project) and run `ca.hccis.travelBudgetPlanner.client.Controller`.
3. Use the menu: `V` view all, `G` get one, `A` add, `U` update, `D` delete, `S` secure service, `X` exit.

A different server can be passed as the first program argument
(IntelliJ: *Run > Edit Configurations > Program arguments*), e.g. `http://localhost:8080/api/TripService/v1/trips`.

## What to try (and what you should see)
| Action | Response |
|---|---|
| V with trips in the database | list of trips (200) |
| G with an id that does not exist | "No trip with id ..." (404) |
| A with a new travel id | "Added: ..." (201) - `totalCost` is calculated by the server |
| A with an existing travel id (e.g. 10001) | "Not added - duplicate" (409) |
| D then D again for the same id | "Deleted" (204) then "No trip" (404) |
| S without a token | 401 |
| S with a valid Google ID token | 200 and the profile |

The client keeps asking until each value is inside the range the server accepts, so the 400 response is easiest to
see in Postman or Swagger (send `numberOfTravelers: 0`).
