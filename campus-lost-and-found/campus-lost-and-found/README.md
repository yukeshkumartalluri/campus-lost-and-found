# Campus Lost & Found

**A Java-based item recovery and management system** — CS F213 Object Oriented Programming project, BITS Pilani Dubai Campus (First Semester 2026–27).

Students report lost and found items, search them, get automatic match suggestions, and claim found items by giving proof of ownership. Administrators (the campus security office) verify claims, mark items as returned and export reports.

![Student dashboard](docs/screenshots/04_student_browse.png)

## Features

| Students | Administrators |
|---|---|
| Register and log in | Dashboard with statistics, category chart and activity log |
| Report **lost** items (with optional reward) or **found** items (with where they are kept) | Verify claims: compare the item with the claimant's proof, approve or reject |
| Live search with filters by type, category and status | Mark items returned, re-open or delete reports |
| **Smart matching** between lost and found reports | View all registered users |
| Claim a found item with proof of ownership | Export reports to TXT / CSV (on a background thread) |
| Track my reports and my claims | |

## Java concepts demonstrated

| Concept | Where |
|---|---|
| Inheritance | `User` → `Student`, `Admin`; `Item` → `LostItem`, `FoundItem`; `BaseDashboard` → `StudentDashboard`, `AdminDashboard` |
| Abstraction | Abstract classes `User`, `Item`, `BaseDashboard`; `DataStore` interface |
| Interfaces | `Identifiable`, `Searchable`, `Reportable`, `Manageable`, `Refreshable`, `DataStore` |
| Polymorphism | `isClaimable()`, `getType()`, `getDashboardTitle()` overridden per subclass |
| Encapsulation | Private fields with getters/setters, validation in the service layer |
| Exception handling | 5 custom exceptions (checked + unchecked), multi-catch, try-with-resources, exception chaining |
| Generics | `Repository<T extends Identifiable>`, `List<? extends Reportable>` |
| File handling | CSV storage, activity log, TXT/CSV report export |
| Database connectivity | JDBC + SQLite with `PreparedStatement` and transactions (commit/rollback) |
| Multithreading | `SwingWorker` exports, event dispatch thread, `synchronized` methods |
| GUI | Java Swing: frames, dialogs, tabs, custom table models, Java2D bar chart |

## Run it

**Quickest:** download [`release/CampusLostFound.jar`](release/CampusLostFound.jar) and run

```
java -jar CampusLostFound.jar
```

**From source** (JDK 11+):

```
# macOS / Linux
./run.sh
# Windows
run.bat
```

Optional: put the SQLite JDBC driver (`sqlite-jdbc-3.46.1.3.jar`, from [xerial/sqlite-jdbc](https://github.com/xerial/sqlite-jdbc/releases)) in `lib/` to store data in an SQLite database. Without it, the app automatically uses CSV files instead.

### Demo logins

| Role | E-mail | Password |
|---|---|---|
| Student | rachit@campus.edu | Student@123 |
| Admin | admin@campus.edu | Admin@123 |

Data is kept in `CampusLostFound-data` in your home folder — delete it to reset the demo data.

## Project structure

```
src/lostfound/
├── Main.java
├── model/        User, Student, Admin, Item, LostItem, FoundItem, Claim, enums
├── interfaces/   Identifiable, Searchable, Reportable, Manageable
├── exceptions/   InvalidInputException, AuthenticationException, DatabaseException,
│                 ItemNotAvailableException, DuplicateUserException
├── db/           DataStore, SqliteDataStore (JDBC), FileDataStore (CSV), Repository<T>
├── service/      AuthService, ItemService (search + matching), ClaimService
├── util/         Validator, PasswordUtil (SHA-256), ActivityLogger, ReportExporter
└── gui/          LoginFrame, dashboards, panels, dialogs, CategoryChartPanel
tests/LogicTest.java   31 automated checks of the business rules
docs/                  report (PDF), UML diagrams, screenshots
web/index.html         browser version of the app (works on phones)
```

## Design

| Class diagram | Architecture |
|---|---|
| ![Class diagram](docs/diagrams/class.png) | ![Architecture](docs/diagrams/arch.png) |

| Use cases | Claim process |
|---|---|
| ![Use case diagram](docs/diagrams/usecase.png) | ![Flowchart](docs/diagrams/flow.png) |

## Screenshots

| Login | Report an item |
|---|---|
| ![Login](docs/screenshots/01_login.png) | ![Report](docs/screenshots/08_report_form.png) |

| Admin overview | Verify claims |
|---|---|
| ![Admin overview](docs/screenshots/11_admin_overview.png) | ![Verify claims](docs/screenshots/12_admin_claims.png) |

## Tests

```
javac -d out $(find src -name "*.java")
javac -cp out -d out tests/LogicTest.java
java -cp "out:lib/*" LogicTest test-data
```

## Report

The full project report is in [`docs/Campus_Lost_and_Found_Report.pdf`](docs/Campus_Lost_and_Found_Report.pdf).

## Team

| Name | Roll number |
|---|---|
| _Name_ | _Roll number_ |
| _Name_ | _Roll number_ |
