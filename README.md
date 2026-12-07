# Travel Budget Planner

CIS2232 Advanced Object Oriented Programming project (Fall 2026)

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

## Repository layout

| Folder | What it is |
|--------|------------|
| `Assignments/Assignment 1` | Console app - files / JSON (Gson) |
| `Assignments/Assignment 2` | Console app - business object + unit tests |
| `Assignments/Assignment 3` | Console app - multithreading |
| `Assignments/Assignment 4` | Web app (Sprint 3 + **Destination Insights** calling external JSON APIs) |
| `Sprints/Sprint 1` | Initial version: teal theme, port 8080, database script, README |
| `Sprints/Sprint 2` | Reports with JDBC DAOs and report files |
| `Sprints/Sprint 3` | MVC CRUD with Spring Data JPA and Spring Validation |
| `Sprints/Sprint 4` | REST API, console client, GraphQL, Swagger, OAuth/JWT, Postman, 69 unit tests |
| `Project/travel_budget_planner_app` | The finished application (everything above combined) plus the Trip Analytics charts page and 63 sample trips |
| `Project/clients_that_use_web_services` | Console client that calls the REST service |
| `Project/postman` | Postman collection |
| `Project/Documentation` | Project topic document |
| `REVISION_NOTES.md` | What was reviewed and fixed, and why |

Every Assignment and Sprint is its **own Maven project** (open its `pom.xml`). Each web application uses
port 8080, so run only one at a time.

## Opening the project in IntelliJ IDEA
- **Everything at once:** *File > Open*, choose the `pom.xml` in this folder, *Open as Project*. IntelliJ lists
  every folder above as a Maven module (View > Tool Windows > Maven).
- **One at a time:** open the `pom.xml` inside the folder you want (for example `Sprints/Sprint 3/pom.xml`).
- **Windows:** extract to a short folder such as `C:\cis2232\` (long paths give "Error 0x80010135: Path Too Long").
  Always open a `pom.xml` (not just a folder) so IntelliJ imports the Maven modules; otherwise Java files show a
  plain coffee-cup icon.
- Set the Project SDK to JDK 21 or newer (*File > Project Structure > Project*). Assignment 1 needs JDK 26 or newer.
- Web applications: start XAMPP MySQL, run that project's `createDatabase.sql`, then run
  `TravelBudgetPlannerApplication`. The final application is `Project/travel_budget_planner_app`.
