-- Travel Budget Planner - database script (run in phpMyAdmin / MySQL Workbench on XAMPP MySQL).
-- WARNING: this script DROPS and recreates the database, so any existing data is lost.
DROP DATABASE IF EXISTS cis2232_travel_budget_planner;
CREATE DATABASE cis2232_travel_budget_planner;
USE cis2232_travel_budget_planner;

DROP TABLE IF EXISTS Trip;
CREATE TABLE Trip
(
    id                 int            NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique id for the trip (database key)',
    travelId           int            NOT NULL UNIQUE COMMENT 'The travel id entered by the user (10000-99999)',
    destinationName    varchar(30)    NOT NULL COMMENT 'The name of the destination',
    numberOfTravelers  int            NOT NULL COMMENT 'How many people are traveling',
    numberOfDays       int            NOT NULL COMMENT 'How many days the trip lasts',
    flightCost         decimal(9, 2)  NOT NULL COMMENT 'Flight cost per traveler',
    hotelCostPerNight  decimal(9, 2)  NOT NULL COMMENT 'Hotel cost per night (charged per traveler, see README formula)',
    foodCostPerDay     decimal(9, 2)  NOT NULL COMMENT 'Food cost per traveler, per day',
    transportationCost decimal(9, 2)  NOT NULL COMMENT 'Total other transportation cost (whole group)',
    activitiesCost     decimal(9, 2)  NOT NULL COMMENT 'Activities cost per traveler',
    travelInsurance    decimal(9, 2)  NOT NULL DEFAULT 0 COMMENT 'Travel insurance cost per traveler (0 = none)',
    otherExpenses      decimal(9, 2)  NOT NULL DEFAULT 0 COMMENT 'Any other expenses (whole group)',
    totalCost          decimal(14, 2) NOT NULL DEFAULT 0 COMMENT 'The calculated total cost of the trip'
) COMMENT 'This table stores details about each planned trip.';

-- Sample data. totalCost was calculated with the README formula:
--   perPersonCost = flightCost + days*hotelCostPerNight + days*foodCostPerDay + activitiesCost + travelInsurance
--   totalCost     = perPersonCost * numberOfTravelers + transportationCost + otherExpenses
INSERT INTO Trip
(travelId, destinationName, numberOfTravelers, numberOfDays,
 flightCost, hotelCostPerNight, foodCostPerDay, transportationCost,
 activitiesCost, travelInsurance, otherExpenses, totalCost)
VALUES
       (10001, 'Paris, France', 2, 7, 950.00, 180.00, 60.00, 150.00, 400.00, 120.00, 100.00, 6550.00),
       (10002, 'Tokyo, Japan', 1, 10, 1950.00, 140.00, 50.00, 200.00, 600.00, 150.00, 250.00, 5050.00),
       (10003, 'Toronto, Canada', 4, 4, 550.00, 120.00, 45.00, 80.00, 300.00, 0.00, 50.00, 6170.00),
       (10004, 'Rome, Italy', 2, 6, 1350.00, 150.00, 55.00, 120.00, 350.00, 95.00, 75.00, 6245.00),
       (10005, 'Cairo, Egypt', 3, 8, 1450.00, 90.00, 35.00, 180.00, 500.00, 0.00, 0.00, 9030.00),
       (10006, 'Barcelona, Spain', 2, 5, 700.00, 130.00, 50.00, 100.00, 250.00, 80.00, 80.00, 4040.00),
       (10007, 'New York, USA', 1, 4, 400.00, 200.00, 70.00, 60.00, 150.00, 0.00, 120.00, 1810.00),
       (10008, 'Sydney, Australia', 3, 12, 2200.00, 170.00, 65.00, 250.00, 700.00, 175.00, 300.00, 18235.00),
       (10009, 'Mumbai, India', 2, 7, 800.00, 60.00, 30.00, 100.00, 200.00, 0.00, 50.00, 3410.00),
       (10010, 'Cape Town, South Africa', 4, 9, 1600.00, 110.00, 40.00, 200.00, 450.00, 110.00, 150.00, 14390.00),
       (10011, 'Marrakech, Morocco', 2, 3, 900.00, 70.00, 25.00, 50.00, 100.00, 0.00, 30.00, 2650.00),
       (10012, 'Bangkok, Thailand', 3, 6, 1100.00, 80.00, 35.00, 150.00, 350.00, 90.00, 100.00, 6940.00),
       (10013, 'Lisbon, Portugal', 1, 5, 600.00, 100.00, 45.00, 70.00, 180.00, 0.00, 60.00, 1635.00),
       (10014, 'Dubai, UAE', 2, 4, 1300.00, 250.00, 80.00, 100.00, 500.00, 130.00, 200.00, 6800.00),
       (10015, 'Amsterdam, Netherlands', 3, 6, 850.00, 140.00, 55.00, 120.00, 300.00, 0.00, 90.00, 7170.00);
