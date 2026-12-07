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
       (10015, 'Amsterdam, Netherlands', 3, 6, 850.00, 140.00, 55.00, 120.00, 300.00, 0.00, 90.00, 7170.00),
       (10016, 'Paris, France', 1, 3, 1075.00, 165.00, 70.00, 175.00, 445.00, 130.00, 0.00, 2530.00),
       (10017, 'Reykjavik, Iceland', 2, 12, 1040.00, 255.00, 85.00, 270.00, 530.00, 0.00, 0.00, 11570.00),
       (10018, 'New York, USA', 2, 7, 435.00, 230.00, 60.00, 100.00, 160.00, 70.00, 80.00, 5570.00),
       (10019, 'Tokyo, Japan', 8, 3, 2260.00, 145.00, 50.00, 675.00, 710.00, 145.00, 200.00, 30475.00),
       (10020, 'London, United Kingdom', 3, 8, 810.00, 235.00, 75.00, 265.00, 365.00, 100.00, 200.00, 11730.00),
       (10021, 'Bangkok, Thailand', 2, 10, 1050.00, 85.00, 35.00, 255.00, 370.00, 85.00, 30.00, 5695.00),
       (10022, 'Bali, Indonesia', 8, 7, 1595.00, 85.00, 30.00, 360.00, 360.00, 0.00, 50.00, 22490.00),
       (10023, 'Vancouver, Canada', 8, 12, 420.00, 215.00, 65.00, 280.00, 240.00, 50.00, 200.00, 33040.00),
       (10024, 'Toronto, Canada', 3, 13, 520.00, 115.00, 45.00, 125.00, 355.00, 65.00, 200.00, 9385.00),
       (10025, 'Dubai, UAE', 2, 11, 1160.00, 250.00, 85.00, 150.00, 575.00, 125.00, 80.00, 11320.00),
       (10026, 'Vancouver, Canada', 3, 3, 495.00, 190.00, 60.00, 135.00, 280.00, 50.00, 0.00, 4860.00),
       (10027, 'Toronto, Canada', 6, 12, 470.00, 135.00, 50.00, 215.00, 310.00, 60.00, 50.00, 18625.00),
       (10028, 'Lisbon, Portugal', 3, 3, 645.00, 90.00, 45.00, 125.00, 180.00, 60.00, 120.00, 4115.00),
       (10029, 'London, United Kingdom', 3, 8, 750.00, 240.00, 75.00, 225.00, 305.00, 110.00, 200.00, 11480.00),
       (10030, 'Sydney, Australia', 2, 6, 2420.00, 170.00, 75.00, 340.00, 840.00, 210.00, 50.00, 10270.00),
       (10031, 'Rome, Italy', 2, 7, 1220.00, 180.00, 50.00, 190.00, 410.00, 100.00, 80.00, 6950.00),
       (10032, 'Barcelona, Spain', 2, 13, 780.00, 140.00, 50.00, 145.00, 295.00, 0.00, 80.00, 7315.00),
       (10033, 'Reykjavik, Iceland', 1, 13, 860.00, 255.00, 80.00, 255.00, 415.00, 115.00, 120.00, 6120.00),
       (10034, 'Mexico City, Mexico', 3, 4, 570.00, 90.00, 30.00, 130.00, 240.00, 0.00, 200.00, 4200.00),
       (10035, 'Paris, France', 2, 11, 975.00, 160.00, 65.00, 265.00, 400.00, 120.00, 0.00, 8205.00),
       (10036, 'Halifax, Canada', 2, 14, 290.00, 140.00, 55.00, 85.00, 180.00, 0.00, 0.00, 6485.00),
       (10037, 'London, United Kingdom', 1, 5, 700.00, 200.00, 60.00, 150.00, 375.00, 100.00, 120.00, 2745.00),
       (10038, 'Toronto, Canada', 2, 6, 610.00, 110.00, 50.00, 125.00, 350.00, 50.00, 120.00, 4185.00),
       (10039, 'Dubai, UAE', 4, 3, 1110.00, 225.00, 75.00, 230.00, 470.00, 115.00, 0.00, 10610.00),
       (10040, 'Bali, Indonesia', 8, 6, 1650.00, 85.00, 25.00, 315.00, 335.00, 120.00, 0.00, 22435.00),
       (10041, 'Cairo, Egypt', 8, 4, 1440.00, 85.00, 30.00, 465.00, 450.00, 0.00, 80.00, 19345.00),
       (10042, 'Tokyo, Japan', 4, 4, 2050.00, 135.00, 60.00, 390.00, 695.00, 135.00, 0.00, 15030.00),
       (10043, 'Rome, Italy', 2, 11, 1340.00, 175.00, 60.00, 180.00, 400.00, 85.00, 0.00, 9000.00),
       (10044, 'Amsterdam, Netherlands', 1, 8, 920.00, 135.00, 65.00, 175.00, 260.00, 70.00, 0.00, 3025.00),
       (10045, 'Rome, Italy', 1, 12, 1255.00, 145.00, 55.00, 150.00, 315.00, 110.00, 50.00, 4280.00),
       (10046, 'Rio de Janeiro, Brazil', 3, 5, 1320.00, 105.00, 35.00, 175.00, 340.00, 80.00, 200.00, 7695.00),
       (10047, 'Sydney, Australia', 1, 9, 1900.00, 195.00, 65.00, 280.00, 645.00, 185.00, 120.00, 5470.00),
       (10048, 'Halifax, Canada', 8, 13, 295.00, 155.00, 65.00, 180.00, 235.00, 35.00, 120.00, 27700.00),
       (10049, 'Paris, France', 8, 6, 1050.00, 195.00, 55.00, 440.00, 355.00, 145.00, 50.00, 24890.00),
       (10050, 'Barcelona, Spain', 2, 10, 705.00, 120.00, 55.00, 165.00, 260.00, 85.00, 120.00, 5885.00),
       (10051, 'Tokyo, Japan', 2, 6, 2005.00, 130.00, 55.00, 320.00, 595.00, 140.00, 80.00, 8100.00),
       (10052, 'Rio de Janeiro, Brazil', 2, 3, 1290.00, 100.00, 40.00, 125.00, 300.00, 90.00, 50.00, 4375.00),
       (10053, 'New York, USA', 4, 10, 470.00, 220.00, 60.00, 100.00, 165.00, 0.00, 30.00, 13870.00),
       (10054, 'Halifax, Canada', 4, 4, 285.00, 140.00, 65.00, 105.00, 185.00, 35.00, 0.00, 5405.00),
       (10055, 'Mexico City, Mexico', 1, 6, 725.00, 100.00, 30.00, 80.00, 200.00, 50.00, 50.00, 1885.00),
       (10056, 'Amsterdam, Netherlands', 2, 3, 910.00, 125.00, 55.00, 215.00, 330.00, 90.00, 120.00, 4075.00),
       (10057, 'Halifax, Canada', 3, 5, 325.00, 130.00, 60.00, 95.00, 180.00, 45.00, 120.00, 4715.00),
       (10058, 'Lisbon, Portugal', 5, 12, 525.00, 110.00, 55.00, 190.00, 215.00, 50.00, 50.00, 14090.00),
       (10059, 'New York, USA', 8, 6, 400.00, 235.00, 65.00, 215.00, 140.00, 0.00, 50.00, 18985.00),
       (10060, 'Vancouver, Canada', 4, 11, 530.00, 170.00, 55.00, 145.00, 310.00, 45.00, 50.00, 13635.00),
       (10061, 'Bangkok, Thailand', 1, 6, 1250.00, 80.00, 30.00, 205.00, 320.00, 0.00, 0.00, 2435.00),
       (10062, 'Paris, France', 2, 13, 835.00, 180.00, 55.00, 190.00, 360.00, 0.00, 30.00, 8720.00),
       (10063, 'Cape Town, South Africa', 8, 11, 1460.00, 115.00, 40.00, 510.00, 445.00, 120.00, 0.00, 30350.00);
