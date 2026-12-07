# Travel Budget Planner - Sprint 4 - Web service API

CIS2232 Advanced Object Oriented Programming project (Fall 2026).

## Development Team

| Role | Name |
|------|------|
| Business Client (BA) | Yasir Al Muhib |
| Lead Developer | Peter Logan |
| Quality Control / PM | Bivan Fedha |

## Description

Travel Budget Planner is a web application that helps people and small groups plan the cost of a trip.
Planning a vacation is hard because there are many expenses to think about: flights, hotels, food,
transportation, activities and other extra costs. The application puts all these expenses in one place and shows the
estimated total cost before anything is booked.

It can be used by travel consultants or small travel planning businesses to quickly estimate vacation costs for
clients, and by individuals, families or groups who want to plan and compare travel budgets on their own.

Users enter details about a trip (destination, number of travelers, number of days and the expected expenses).
The application calculates the total estimated cost automatically and also shows the estimated cost for each traveler.

## Color

Main color: **Teal** (`#008080`). Light teal `#e0f2f2`, dark teal `#004d4d`.

## Required Fields

| Field | Type | Description |
|-------|------|-------------|
| id | int | Unique identifier for the database table (generated) |
| travelId | int | Identifier for a trip, entered by the user (10000 - 99999, must be unique) |
| destinationName | String | The destination (maximum 30 characters) |
| numberOfTravelers | int | How many people are going (1 - 100) |
| numberOfDays | int | How many days the trip lasts (1 - 365) |
| flightCost | double | Flight cost **per traveler** |
| hotelCostPerNight | double | Hotel cost per night, charged **per traveler** (BA formula) |
| foodCostPerDay | double | Food cost per traveler, per day |
| transportationCost | double | Transportation cost for the **whole group** |
| activitiesCost | double | Activities cost **per traveler** |
| travelInsurance | double | Travel insurance cost **per traveler** (0 = no insurance) |
| otherExpenses | double | Other expenses for the **whole group** |
| totalCost | double | Calculated by the application - never typed in |

All money values must be between 0 and 999,999.99.

## Calculation

The `totalCost` field is populated by `TripBO.calculateTripCost` using the formula from the BA:

```
perPersonCost = flightCost
              + (numberOfDays x hotelCostPerNight)
              + (numberOfDays x foodCostPerDay)
              + activitiesCost
              + travelInsurance

totalCost     = (perPersonCost x numberOfTravelers) + transportationCost + otherExpenses
```

The cost per traveler shown in the reports is `totalCost / numberOfTravelers`.

Example (sample trip 10001, Paris): perPersonCost = 950 + 7x180 + 7x60 + 400 + 120 = 3,150.00;
totalCost = 3,150 x 2 + 150 + 100 = **6,550.00**.

## Report Details

All three reports are produced with JDBC DAO classes (`TripReportDAO`). Each report is shown on the screen **and**
written to a text file (see "Report files").

| Report | Input | Output |
|--------|-------|--------|
| View All Trips | none | every trip: ID, destination, travelers, days, total cost, cost per person + summary |
| Filter by Destination | a drop-down of the destinations in the database ("All" is allowed) | the trips to that destination + summary |
| Filter by Travelers | a drop-down of the traveler counts in the database ("Any" is allowed) | the trips with exactly that many travelers + summary |

Summary statistics on every report: total number of trips, total combined cost, average cost per trip.

### Report files
Folder: `c:/cis2232/` (change it with `app.report.folder` in `application.properties`; the folder is created
automatically). File name = report type + date/time, for example:
`TripSummaryAllTrips20261105153000.txt`, `TripSummaryByDestination20261105153000.txt`,
`TripSummaryByTravelers20261105153000.txt`.

## What is in Sprint 4
| Requirement | Where |
|---|---|
| REST: get all, get one, delete, add (post) (+ update) | `rest/TripService` at `/api/TripService/v1/trips` |
| Invalid POST data returns an HTTP error code | **400** with the list of bad fields; **409** when the travelId already exists |
| Client application that calls the service | `client/` (console application, its own Maven project) |
| GraphQL - view / add entities | `graphql/` + `resources/graphql/trip.graphqls`, browser page at <http://localhost:8080/graphql-console> (GraphiQL at `/graphiql` if your network allows its CDN files) |
| Unit tests (REST controller, service, validation, security, serialization) | `src/test/java/...` - 69 tests, see REVISION_NOTES.md section 4b |
| Swagger | <http://localhost:8080/swagger-ui.html> |
| OAuth to secure a REST service | `/apisecure/**` needs a Google JWT (`security/`) |
| Postman | `postman/TravelBudgetPlanner_Sprint4.postman_collection.json` |

### REST responses
| Call | Success | Errors |
|---|---|---|
| `GET /api/TripService/v1/trips` | 200 + list (204 if there are no trips) | |
| `GET .../trips/{id}` | 200 | 404 |
| `POST .../trips` | 201 + `Location` header | 400 invalid data, 409 duplicate travelId |
| `PUT .../trips/{id}` | 200 | 400, 404, 409 |
| `DELETE .../trips/{id}` | 204 | 404 |

The server always calculates `totalCost` itself; a `totalCost` sent by a client is ignored.

### Testing the secured service (OAuth / JWT)
`GET /apisecure/v1/user-profile` and `GET /apisecure/v1/trips/summary` need `Authorization: Bearer <Google ID token>`.
1. Open <https://developers.google.com/oauthplayground>.
2. Step 1: type the scopes `openid email profile`, click **Authorize APIs** and sign in with a Gmail account.
3. Step 2: click **Exchange authorization code for tokens** and copy the `id_token` value from the response.
4. Postman: paste it into the collection variable `jwt`. Swagger: click **Authorize** and paste it.
5. Without a token (or with a wrong one) you get **401**; with a valid token from a Gmail address you get **200**.
   A valid token from another e-mail domain gets **403** (`app.security.allowed-email-suffix`).

The token is checked against Google's public keys, so no secret is stored in this project. ID tokens expire after about an hour.

### Run the unit tests
`mvn test` (or the green arrows in IntelliJ). They use Mockito and MockMvc, so they need neither MySQL nor a running server.
The controller and security tests use `@WebMvcTest` + `MockMvc` (the first run downloads `spring-security-test`).
To check the Google client id, put your client id in `app.security.google-client-id` (blank = not checked).

## Technology Stack

- Java 21, Maven, Spring Boot 3.2.5
- Spring MVC + Thymeleaf (shared layout fragments in `templates/fragments/layout.html`)
- MySQL 8 / MariaDB through XAMPP, database `cis2232_travel_budget_planner`
- Spring Data JPA, Spring Validation, springdoc-openapi 2.5.0 (Swagger), Spring for GraphQL, Spring Security OAuth2 resource server (JWT), JUnit 5 + Mockito

## Run it (IntelliJ IDEA)

1. Start **MySQL** in the XAMPP control panel.
2. Run `src/main/resources/db/mysql/createDatabase.sql` in phpMyAdmin (it **drops and recreates** the database).
3. Change `spring.datasource.password` in `application.properties` if your MySQL root user has a password.
4. Open this folder in IntelliJ (*File > Open* and pick the `pom.xml`), wait for Maven to import, then run
   `TravelBudgetPlannerApplication`.
5. Browse to <http://localhost:8080>.

Only one application can use port 8080 at a time - stop the previous sprint before starting another.
