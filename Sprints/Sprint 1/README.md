# Travel Budget Planner - Sprint 1 - Initial version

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

## What is in Sprint 1
- **Work Item 1** - this README specifies the fields, the calculation and the reports (like the instructor's example).
- **Work Item 2** - the teal color theme (`static/css/styles.css`, `app.theme.color*` in `application.properties`).
- **Work Item 3** - project name and `server.port=8080` in `application.properties`.
- **Work Item 4** - `src/main/resources/db/mysql/createDatabase.sql` created from the BA's fields.

The only page is the home page. The database is not used by the application yet.

## Technology Stack

- Java 21, Maven, Spring Boot 3.2.5
- Spring MVC + Thymeleaf (shared layout fragments in `templates/fragments/layout.html`)
- MySQL 8 / MariaDB through XAMPP, database `cis2232_travel_budget_planner`

## Run it (IntelliJ IDEA)

1. Start **MySQL** in the XAMPP control panel.
2. Run `src/main/resources/db/mysql/createDatabase.sql` in phpMyAdmin (it **drops and recreates** the database).
3. Change `spring.datasource.password` in `application.properties` if your MySQL root user has a password.
4. Open this folder in IntelliJ (*File > Open* and pick the `pom.xml`), wait for Maven to import, then run
   `TravelBudgetPlannerApplication`.
5. Browse to <http://localhost:8080>.

Only one application can use port 8080 at a time - stop the previous sprint before starting another.
