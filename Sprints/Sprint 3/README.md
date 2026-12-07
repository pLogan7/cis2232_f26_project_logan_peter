# Travel Budget Planner - Sprint 3 - MVC CRUD, Spring Data JPA and validation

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

## What is in Sprint 3
- `entity/Trip` + `repository/TripRepository` - **Spring Data JPA**.
- `controller/TripController` - **list, add, update, delete** (delete is a POST with a confirmation).
- **Spring Validation** - annotations on `Trip` (`@NotNull`, `@Min`, `@DecimalMin` ...) checked with `@Valid`;
  errors show next to each field. A duplicate Travel ID is reported on the Travel ID field.
- The Sprint 2 reports are kept (JDBC DAO + file output).

## Technology Stack

- Java 21, Maven, Spring Boot 3.2.5
- Spring MVC + Thymeleaf (shared layout fragments in `templates/fragments/layout.html`)
- MySQL 8 / MariaDB through XAMPP, database `cis2232_travel_budget_planner`
- Spring Data JPA (Hibernate) + Spring Validation

## Run it (IntelliJ IDEA)

1. Start **MySQL** in the XAMPP control panel.
2. Run `src/main/resources/db/mysql/createDatabase.sql` in phpMyAdmin (it **drops and recreates** the database).
3. Change `spring.datasource.password` in `application.properties` if your MySQL root user has a password.
4. Open this folder in IntelliJ (*File > Open* and pick the `pom.xml`), wait for Maven to import, then run
   `TravelBudgetPlannerApplication`.
5. Browse to <http://localhost:8080>.

Only one application can use port 8080 at a time - stop the previous sprint before starting another.
