# Revision Notes - what was reviewed, what was fixed, and why

This file explains every change in plain language, so you can learn from it and explain it to your instructor.
Where it says **"Why it matters"** it is a general programming lesson, not just a one-off fix.

---------------------------------------------------------------------------------------------------

## 0. How to run things (IntelliJ)

1. **File > Open** and choose the `pom.xml` in the top folder. IntelliJ shows every Assignment, Sprint and the
   Project as Maven modules. (Or open any single folder's `pom.xml`.)
2. Set the Project SDK to JDK 21 or newer. (Assignment 1 targets Java 26, as in your original, so it needs JDK 26+.)
3. Web applications: start XAMPP **MySQL**, run that project's `src/main/resources/db/mysql/createDatabase.sql`,
   run `TravelBudgetPlannerApplication`, browse to <http://localhost:8080>.
4. All web applications use **port 8080** - stop one before starting another.
5. **Windows: extract to a SHORT folder** such as `C:\cis2232\` (not Downloads, Desktop or OneDrive). Windows
   Explorer refuses paths over 260 characters ("Error 0x80010135: Path Too Long"). The deepest file here is about
   150 characters from the top folder, so the folder you extract into must be under roughly 100 characters.
   Extracting with 7-Zip also avoids the limit. If a file is skipped, IntelliJ shows Java files with a plain
   orange coffee-cup icon (see section 0b), so delete the half-extracted folder and extract again.
6. The old `.idea` folders and `target` folders were removed from the zip. IntelliJ recreates them automatically;
   they were machine specific (including your database connection cache).

**0b. Orange coffee-cup icons in IntelliJ.** A Java file with a plain coffee-cup icon (instead of a blue "C" or
"I" class icon) is not inside a Maven *source root*, so IntelliJ treats it as a loose file. Causes: the folder was
opened instead of the `pom.xml`, the extract was incomplete, or Maven has not imported yet. Fix: *File > Close
Project*, delete any `.idea` folder, then *File > Open* and pick a `pom.xml` (choose *Open as Project*, *Trust
Project*). Wait for the Maven import bar, or click the Maven tool window's *Reload All Maven Projects* button.
For one stubborn module: right-click its `pom.xml` > *Add as Maven Project*.

**0c. GraphiQL stuck on "Loading...".** Spring's `/graphiql` page downloads React and the editor from a public
CDN. If your network, a firewall or an ad blocker blocks that, the page never leaves "Loading...". Open the browser
developer tools (F12 > Console/Network) to see the blocked files. The nav bar's **GraphQL** link now opens
`/graphql-console`, a page built into the app (no CDN) that sends queries to the same `/graphql` endpoint, with
buttons for view all, view one, search, add and delete. `/graphiql` still works when the CDN is reachable.

---------------------------------------------------------------------------------------------------

## 1. The biggest finding: the formula did not match the BA's README

The BA's README says `travelInsurance` is a **double** (a dollar amount) and gives the formula
`perPersonCost = flight + days x hotel + days x food + activities + insurance`,
`totalCost = perPersonCost x travelers + transportation + other`.

Your code (all sprints and the Project) treated insurance as a **boolean** that added a flat $149.99. That is a
different product from what the business client specified. It now follows the BA's README exactly:

* `travelInsurance` is a `double` everywhere (entity, SQL `decimal(9,2)`, forms, REST, GraphQL, console apps).
  Enter `0` for "no insurance".
* `TripBO` implements the formula in one place: `calculatePerPersonCost`, `calculateTripCost`,
  `calculateCostPerTraveler`. The README, the SQL seed data and the tests were all recalculated with it.
  Example: Paris = 3,150.00 per person, 6,550.00 total.

**Why it matters:** the README is the contract with the client. When code and contract disagree, the code is the bug.
**Please confirm with your BA** that "per traveler" is what he means for flight, hotel, food, activities and
insurance (this is how the formula in his README reads, and the form labels now say so).

## 2. Bugs and logic errors fixed (Sprints 1-3 and the Project)

| # | Problem found | Fix | Why it matters |
|---|---------------|-----|----------------|
| 1 | Boolean flat-rate insurance (see section 1) | `double` per traveler | Match the specification |
| 2 | Sprint 1/2 had a `destinationId` field that is not in the BA's field list (the SQL even described it as an "index in a destinations list" that nothing used) | Removed from the table, model, DAO and form | Only build what was specified |
| 3 | **Delete was a GET link** (`/trips/delete/5`). A browser prefetch, a crawler or a mistyped URL could delete data | Delete is now a **POST** from a small form with a confirm box | GET must never change data |
| 4 | Reports wrote to `c:\cis2232\` and **silently failed** if the folder did not exist (the exception was only printed to the console) while the page still said "exported" | The folder is created automatically, the path is a setting (`app.report.folder`), the page shows the real file path, or a warning if writing failed | Never report success you did not verify |
| 5 | "View All Trips" was never written to a file, but Sprint 2 says *every* report is saved | All three reports save a file; names are `TripSummaryAllTrips...`, `TripSummaryByDestination...`, `TripSummaryByTravelers...` + `yyyyMMddHHmmss`, like the example in the requirements | Follow the requirement text |
| 6 | `totalCost decimal(9,2)` can overflow (100 travelers x $999,999.99 flights is far above 9,999,999.99) | `decimal(14,2)` | Size columns for the *largest* legal value |
| 7 | Cost per person divided by `numberOfTravelers` with no guard (a 0 would crash a whole report, or give `Infinity`) | Guarded in the DAO and in `TripBO.calculateCostPerTraveler` | Never trust data you did not just validate |
| 8 | Floating point money (`0.1 + 0.2`) could store values like `1669.9999999999998` | `TripBO.round` rounds to cents (BigDecimal, half-up) | Round money at the boundary |
| 9 | The same header/nav/footer was copy-pasted into 8-10 templates, and Sprint 1's menu had links to pages that did not exist yet (dead links) | One `fragments/layout.html`; each sprint's menu only lists what exists in that sprint | Don't repeat yourself |
| 10 | Sprint 3 duplicate-Travel-ID check used a model flag and a separate error box; edit compared old and new ids by hand | The error is attached to the Travel ID *field* (`rejectValue`), and edit only complains if a *different* trip owns the id | Use the framework's error mechanism |
| 11 | A comment/SQL said the travel id range was 9999-99999; the validation said 10000-99999 | Everything says 10000 - 99999 | Comments must not lie |
| 12 | Sprint 2's add/edit controller said "Validates input" in its Javadoc but did no validation (an empty Travel ID reached the database call as `null`) | `TripBO.validate` returns a list of errors that the page shows; the Sprint 2 form no longer relies on the browser's `required` attribute | Browser checks can be bypassed; comments must match the code |
| 13 | Edit/delete of a trip that no longer exists (for example deleted in another browser tab) just redirected to the list with no explanation | A friendly flash message on the list page | Tell the user what happened |
| 14 | `thymeleaf-extras-springsecurity6` was in the Sprint 3 pom but Spring Security was not used (unused dependency); Sprint 1 pom pulled JPA with no database use | Poms trimmed to what each sprint uses; unique `artifactId` per project | Fewer dependencies = fewer surprises |

Sprint 3's JPA entity, repository, controller and validation approach were already sound; they were kept and
cleaned up (the repository now returns `Optional`, the controller uses constructor injection instead of `@Autowired` fields).

## 3. Bugs fixed in the console assignments

* **Assignment 1** - the app had no Edit option and did not capture all 13 BA fields; the file path comment and
  package did not match the folder. Now: Add / Edit / View / eXit, all 13 fields, one JSON object per line
  (Gson), a `TreeMap` keyed by travel id, overwrite prompt, sample trips created if the file is missing, bad lines skipped.
* **Assignment 2** - same formula fix; `TripBO` + 16 unit tests (3 written TDD-style first, 13 more) all passing.
* **Assignment 3** - threads wrote one file per write and read shared data without synchronization. Now there is one
  thread-safe `TripAccumulator`, one report file per run, `Thread` vs `Runnable` shown side by side
  (`ConsoleTripThread extends Thread`, `DialogTripThread implements Runnable`), and **Cancel** on a dialog is no
  longer treated as "0".
* **All console programs** - typing letters where a number was expected threw an uncaught
  `NumberFormatException` and ended the program. `CisUtility` now keeps asking until the input is usable.

## 4. Sprint 4 (new) - how each requirement is met

| Requirement | Where |
|---|---|
| get all / get one / delete / add (post) | `rest/TripService`, path `/api/TripService/v1/trips` (same pattern as the instructor's `/api/SquashMatchService/v1/squashMatches`) |
| Right HTTP code for bad POST data | `400` + JSON listing each bad field; `409` if the travelId already exists; `201` + `Location` header on success |
| Client application | `Sprints/Sprint 4/client` (also in `Project/clients_that_use_web_services/...`) |
| GraphQL view/add | `resources/graphql/trip.graphqls` + `graphql/TripGraphQLController`, browser page `/graphql-console` (or `/graphiql`) |
| 4 unit tests (2 REST) | Now 69 tests - see section 4b (the teacher's "Unit Testing with REST" topic) |
| Swagger | `/swagger-ui.html` (springdoc) |
| OAuth to secure a service | `/apisecure/v1/user-profile` and `/apisecure/v1/trips/summary` need a Google JWT; modeled on the instructor's `SecurityConfig` |
| Postman | `postman/TravelBudgetPlanner_Sprint4.postman_collection.json` with a test script on every request |

Design decisions you can defend:

* **404 vs 204.** "Get all" returns 204 when the table is empty (as in the instructor's example), but "get one" and
  "delete" return **404** for a missing id - the instructor's example returned 204 there, which tells the client
  "success, nothing to show" even though the id does not exist.
* **The server calculates `totalCost`.** A client can not set it; that stops someone posting a $1 total.
* **The server uses the same validation as the web form** (`@Valid` on the same entity), so the rules live in one place.
* **Security stays focused**: only `/apisecure/**` needs a token, so the website, Swagger and GraphiQL work without
  signing in. The decoder checks the signature (Google's public keys), expiry and issuer. The topic document also
  says the token must be made for *your* Google Client ID (the audience), so `GoogleAudienceValidator` checks that
  too once you put your id in `app.security.google-client-id` (blank = check skipped, so nothing breaks before you
  have created the Google Cloud project).
* **CSRF protection is switched off** (as in the instructor's config) because REST clients do not send CSRF tokens.
  This is acceptable here because the only protected resources use bearer tokens, not cookies.

## 4b. Sprint 4 unit tests, rebuilt from the teacher's "Unit Testing with REST" topic

The first version had only the 4 tests the sprint asked for. The topic document asks for tests **per layer**, with the
happy path, invalid input, not found, boundaries, exception handling and security. Sprint 4 now has **69 tests**:

| Topic category | Test class (in `src/test/java/...`) | What it proves |
|---|---|---|
| Controller tests (`@WebMvcTest` + `MockMvc`) | `rest/TripControllerTest` (13) | URLs, methods, JSON and status codes: 200, 201 + Location, 204, 400 + field errors, 404, 409, 500 |
| Service tests (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`) | `rest/TripServiceTest` (14), `bo/TripBOTest` (9) | REST logic and the BA cost formula without a database; boundaries (0 travelers, 1 traveler / 1 day, rounding) |
| Validation tests | `entity/TripValidationTest` (8) | Missing fields, blank / too long destination, travel id 10000-99999, travelers 1-100, days 1-365, negative costs |
| Exception handling tests | `rest/TripControllerTest` (database failure becomes a clean 500 via the new `ApiExceptionHandler`), `graphql/TripGraphQLControllerTest` (7) | Bad input and duplicates are rejected with a clear message; nothing is saved |
| Serialization tests | `rest/TripSerializationTest` (3) | Trip to JSON and JSON to Trip keep every value |
| Authentication / authorization | `rest/SecureTripControllerTest` (7), `security/SecurityHelperTest` (5), `security/GoogleAudienceValidatorTest` (3) | No token or a bad token = 401; valid token but e-mail not allowed = 403; allowed e-mail = 200 |
| Repository tests | not included | They need a database (for example H2) and a test configuration. The repository only holds Spring Data query methods, which are exercised through the running application. |

New in the pom: `spring-security-test` (test scope), which lets MockMvc send a ready-made JWT. New in the code:
`ApiExceptionHandler` (database failure = 500 JSON, only for the Trip service so the 400 / 401 / 403 answers are
untouched) and `GoogleAudienceValidator`.

Why `UtilityRest` in the client is not a copy of the teacher's: his example uses `new URL(...)`, which is deprecated in
current JDKs, and it throws on any status other than 200 (so 204 and 404 would crash the client). The client's
`UtilityRest` does the same job (call a URL, get the JSON back) with `java.net.http.HttpClient` and returns the status
code and body so the menu can react to 204, 400, 404 and 409.

## 5. Assignment 4 (new) - Destination Insights

* A main-menu item **Destination Insights** (`/insights`) in a copy of the Sprint 3 application (also in the final Project).
* Four free APIs that need no key, **each call using data from the previous one** (this is what makes the JSON
  "more complex"): geocoding -> forecast (latitude/longitude) -> country facts (country code) -> exchange rate (currency code).
* The JSON is nested (objects in objects, arrays of objects, parallel arrays, an object whose *keys* are data such as
  `"currencies": {"EUR": {...}}`), parsed with **org.json** in `InsightsParser`, using `opt...` methods so a missing key
  can not crash the page.
* **Country facts API changed (Dec 2026):** `restcountries.com/v3.1` now answers `"This API version has been deprecated"` and v5 needs an account/API key. Country facts now come from the key-less `www.apicountries.com/alpha/{code}`. The parser accepts several response layouts and, if none matches, the page shows a warning with the start of the response instead of blank values. The URL is a setting (`app.insights.country-url`).
* The page also converts your saved trips' totals into the destination currency.
* **12 unit tests** parse realistic sample JSON and run the whole chain with a fake downloader (no internet needed).
* **Action for you:** the assignment says to *confirm the API with the instructor* - please do that before submitting.
  If he prefers a different API, only `InsightsParser` and `DestinationInsightsService` need to change.

## 5b. Trip Analytics charts (final Project only)

A new page, `/analytics` (menu item **Charts**), shows pie and bar charts built from the trips in the database. It exists
**only in `Project/travel_budget_planner_app`**; the Sprints and Assignment folders are unchanged.

| Chart | Type | What it shows |
|---|---|---|
| Average cost per person by destination | bar | total cost of all trips to a place / all travelers who go there |
| Average cost per person per day by destination | bar | total cost / (travelers x days) - what one person spends in a day |
| Total budget by destination | bar | all trips to the same place added together |
| Where the money goes | pie | flights, hotels, food, activities, insurance, transportation, other (adds up to the total budget) |
| Trips by group size | pie | solo, couple, small group (3-5), large group (6+) |

Also on the page: trips, destinations, travelers, total budget, average per person and the most expensive destination.

How it works (and why):
* **Averages are weighted** (total money / total people), not an average of averages, so a 10-person trip counts more
  than a solo trip. The unit tests prove this with a hand-worked example.
* **No chart library.** The page draws plain SVG from numbers worked out in Java (`ChartFactory`). GraphiQL got stuck
  on "Loading..." because it needs files from the internet; this page cannot have that problem, and the maths can be unit tested.
* **Same cost formula as everything else.** `TripAnalytics` uses `TripBO.calculateTripCost`, so the charts always agree with the Trips page.
* **Safe with user text.** Destination names are escaped by Thymeleaf (a test checks that `<script>` shows as text).
* **Friendly failures.** No trips = a message; MySQL stopped = a message, not an error page.
* **Sample data:** the Project's `createDatabase.sql` has 63 trips in 22 destinations (the original 15 plus 48 more with repeated destinations, so the averages mean something). The extra rows use a fixed random seed and obey every validation rule (travel ids 10001-10063).
  Run the script again to reset. The Sprints keep their own 15 rows.
* **Tests (new):** `TripAnalyticsTest` (15), `ChartFactoryTest` (14), `AnalyticsServiceTest` (1), `AnalyticsControllerTest` (4, renders the real templates).

## 6. What was tested here, and what was not (please read)

This workspace has no internet access for Maven, so Spring Boot, Hibernate, MySQL and the real libraries could not
be downloaded. Therefore:

* **Run and verified here:** the 29 pure-Java analytics tests (`TripAnalyticsTest`, `ChartFactoryTest`) and an image render of all five charts for the 63 sample trips; the 9 `TripBOTest` and 3 `TripSerializationTest` tests of Sprint 4 (the serialization ones against the real Jackson library); Assignments 1-3 (scripted runs, 16 unit tests); the `TripBO` formula against all 15
  SQL sample rows (0 mismatches); the 12 Assignment 4 tests (against a small stand-in for org.json); the console
  REST client against a fake server (get, add, 409 duplicate, delete, 404, 401/200 secure calls).
* **Checked only by the compiler against stand-in Spring classes (type-check, not run):** all Spring code, the
  Thymeleaf pages, the GraphQL/security classes were read through carefully but **never started**.
* **The Thymeleaf templates of the charts page (`analytics.html`, `fragments/charts.html`) were never rendered by Thymeleaf here**; `AnalyticsControllerTest` will catch a mistake in them. The other Sprint 4 tests (MockMvc, Mockito, security, validation) were type-checked against stand-ins only and
  have never been run.** Expect that the first `mvn test` may show a failure or two that I could not see; send me the
  failing test name and message.
* **So the first real run is yours.** If something does not start, send me the first red error line from IntelliJ.

Likely first-run hiccups and fixes:

| Symptom | Fix |
|---|---|
| `Port 8080 was already in use` | Stop the other sprint (red square in IntelliJ's Run window) |
| `Communications link failure` / `Access denied for user 'root'` | Start MySQL in XAMPP; set `spring.datasource.password` |
| `Unknown database` | Run that project's `createDatabase.sql` first |
| `Byte Buddy ... Java 27 is not supported` | Run with VM option `-Dnet.bytebuddy.experimental=true` (Run > Edit Configurations > VM options), or use a JDK 21 |
| Insights page says the exchange rate is unavailable | Not every currency is covered by Frankfurter; or change `app.insights.exchange-url` (comment in `application.properties`) |
| Secure service always 401 | Token expired (about 1 hour) or not a Google *ID token* - use the `id_token` value, not the `access_token` |

## 7. Not done (Sprint 5 is outside this request)

Sprint 5 asks for: search by a field other than the id on the list page, nicer add/list formatting, a business rule
that Spring validation can not express, and two more unit tests. The code is ready for these
(`TripRepository.findByDestinationNameContainingIgnoreCase` already exists; `TripBO` is the place for the new rule).

## 8. Git

Your `.git` history is untouched. Nothing was committed: review the changes in IntelliJ's *Commit* window
(or `git diff`), and commit them yourself with messages that reference the issue numbers, as the Sprint requirements ask.
