# Furzefield Leisure Centre Booking System — Design & Implementation Report

Module: 7COM1025 Programming for Software Engineers
Academic Year: 2025/26

---

## 1. Introduction

This report describes the design, implementation, and testing of a booking management system for the Furzefield Leisure Centre (FLC). The centre offers different group exercise lessons (Yoga, Zumba, Aquacise, Box Fit, Body Blitz) on Saturdays and Sundays, with three timeslots per day (morning, afternoon, evening) and a per-lesson capacity of four members. The system lets members inspect the timetable in several ways, book or change bookings subject to capacity and time-conflict rules, submit reviews after attending, and produce two aggregate reports after any number of weekends.

The application is a self-contained Java program with no external database, built with Maven and tested with JUnit 5.

---

## 2. Assumptions

The brief leaves a number of operational questions to the designer. The following assumptions have been made explicit:

1. **Attendance model.** A member is considered to have "attended" a lesson if their booking is active at the moment they submit a review; the system does not model physical presence separately.
2. **One review per member per lesson.** The brief does not prohibit multiple reviews per lesson, but allowing them would distort the average-rating metric. The system therefore rejects a second review from the same member for the same lesson.
3. **Time conflict definition.** A conflict occurs when the same member tries to hold two *active* bookings with the same (weekendNumber, day, timeslot) triple.
4. **Booking identity.** Each call to `book()` creates a new `Booking`. A "change" mutates the existing booking rather than creating a cancelled-plus-new pair, so the audit trail is shorter and easier to read.
5. **Income.** Computed per lesson as `price × numberOfActiveBookings`. Because the brief states that price does not vary by timeslot, income is aggregated purely by exercise type for the income report.
6. **Weekend numbering.** Weekends are numbered 1..8. The "after four weekends" reporting requirement is implemented as a parameter (`uptoWeekendInclusive`) so the user can print reports for any prefix of the data.
7. **No external persistence.** Consistent with the brief, the program starts with a seeded in-memory state and does not read or write files.
8. **No authentication.** Consistent with the brief, members are addressed by their ID; no passwords or security protocol are implemented.
9. **Exercise uniqueness.** Exercise names are case-insensitive unique keys; "Yoga" and "yoga" refer to the same exercise.
10. **Seeded data.** At least 4 exercises, 10 members, 48 lessons (8 weekends × 3 timeslots × 2 days), and 20+ reviews are pre-loaded so reports are meaningful from the first run.

---

## 3. Overall Structure and Design

### 3.1 Package layout

```
com.flc
├── model        POJOs and enums (Member, Exercise, Lesson, Booking, Review, Day, Timeslot, Rating)
├── exception    Custom unchecked exceptions for business-rule violations
├── repository   Generic in-memory repository + per-entity repositories
├── service      TimetableService, BookingService, ReviewService, ReportService
├── util         DataSeeder (pre-loads a realistic demo dataset)
└── ui           Main, AppContext (composition root), ConsolePrinter
```

### 3.2 Class diagram

See `docs/class-diagram.puml` (PlantUML). The diagram highlights:
- Aggregation of `Member` into `Lesson` up to `MAX_CAPACITY` (4).
- One `Booking` per `(Member, Lesson)` pair; `Booking` transitions `ACTIVE → CANCELLED`.
- `Review` is always attached to both a `Member` and the `Lesson` it refers to.
- `InMemoryRepository<T>` is a generic base class for all repositories.
- Services depend only on repositories, not on each other.
- `AppContext` is the composition root; it owns one instance of every repository and service.

### 3.3 Key design choices

**Composition root (`AppContext`).** Object graphs are wired in one place, making it trivial to replace in-memory repositories with a database-backed implementation later. Tests use `ServiceTestBase` which wires a *fresh* context per test for isolation.

**Generic in-memory repository.** All repositories inherit `InMemoryRepository<T>` and only specify the id-extraction function and any query methods specific to that entity. This removed nearly all duplicated CRUD code.

**Immutability where possible.** `Exercise`, `Member`, `Rating` and the report rows (`record` classes) are immutable. `Lesson` and `Booking` are mutable only through explicit mutator methods that also enforce invariants (capacity, status transitions).

**Invariants live on the aggregate.** `Lesson` itself enforces capacity and duplicate membership; `Booking` enforces status transitions. Services coordinate between aggregates (conflict detection, reviews from attending members only) but do not re-enforce invariants the model already owns.

**Separation of display from domain.** `ConsolePrinter` formats rows. The services return plain data (lists and records). The UI is therefore replaceable by a Swing or web layer with zero changes to the domain.

---

## 4. JUnit Tests

The project contains **63 tests across 8 test classes**, all passing. The suite includes:

| Area | Representative tests |
|---|---|
| `Rating` | boundary values 1..5 accepted; 0, −1, 6 rejected; labels match the brief |
| `Member` | validation of blank id/name/email; equality by id |
| `Lesson` | capacity is 4; 5th add throws; duplicate member rejected; average rating math; income math |
| `BookingService` | book creates active booking; full-lesson rejection; same-slot time conflict detection; conflict-free across different weekends/days; change relocates member; change fails when target full; cancel frees seat; lookups for unknown member/lesson/booking throw |
| `TimetableService` | filter by day, exercise (case-insensitive), weekend; sorting by weekend then timeslot; nulls rejected |
| `ReviewService` | attendance requirement; duplicate review rejected; rating boundary enforced; rating updates lesson average |
| `ReportService` | attendance rows include counts and averages; weekend cutoff excludes later lessons; highest-income identified; income report sorted descending |
| `DataSeederIntegrationTest` | seeded dataset satisfies spec minimums (≥4 exercises, ≥10 members, 48 lessons, ≥20 reviews); reports run end-to-end |

All tests are written using JUnit Jupiter, and the Rating boundary tests use `@ParameterizedTest` with `@ValueSource` to keep the assertions concise.

### Running the tests

```
mvn test
```

Output:

```
[INFO] Tests run: 63, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 5. Refactoring

Several refactorings were applied during development:

1. **Extract generic repository.** The five repositories were initially almost-identical classes with their own `Map<String, T>` stores. They were consolidated into `InMemoryRepository<T>`, removing ~150 lines of duplicated code. Subclasses now only declare their id-extractor and any entity-specific queries.
2. **Push invariants into `Lesson`.** Capacity checks were initially in `BookingService`. They were moved into `Lesson.addMember()` so the model is never in an inconsistent state even if a new caller forgets to check.
3. **Extract `ConsolePrinter`.** The original `Main.run()` was ~400 lines with inline formatting. All printing was extracted into `ConsolePrinter`, which keeps `Main` focused on input parsing and control flow.
4. **Replace DTO classes with `record`s.** `LessonAttendanceRow` and `ExerciseIncomeRow` were originally POJOs with boilerplate constructors, accessors, and `equals`/`hashCode`. Converting them to Java 17 records eliminated ~80 lines and made intent clearer.
5. **Shared test harness.** Service tests originally duplicated their repo + service wiring in each file. A shared `ServiceTestBase` now exposes a `setupFresh()` hook plus convenience factory methods (`addMember`, `addLesson`, etc.).
6. **Centralised conflict check.** `BookingService.book()` and `BookingService.changeBooking()` both needed conflict detection, but change had to *exclude* the booking being changed. A single `hasConflictExcludingBooking(..., excluded)` method is used by both; the public `hasConflict` is a thin wrapper.

---

## 6. Design Patterns and Principles

**Patterns used:**

- **Repository pattern** (`InMemoryRepository<T>` and subclasses) — isolates persistence concerns from the domain and makes it trivial to substitute a different backing store.
- **Template method** — the generic repository implements the structure of CRUD operations while subclasses extend it with specialised queries.
- **Composition root** (`AppContext`) — a single class that composes the entire object graph, avoiding any static/singleton coupling from the services.
- **Data Transfer Object (record)** — `LessonAttendanceRow` and `ExerciseIncomeRow` are lightweight records returned from the report service, decoupling presentation from domain objects.
- **Factory method** — `AppContext.seeded()` constructs a fully-wired, pre-populated application instance suitable for both the console runner and integration tests.

**SOLID principles applied:**

- **SRP.** `BookingService` only handles bookings; `ReviewService` only handles reviews; `ConsolePrinter` only handles formatting; `DataSeeder` only handles seeding.
- **OCP.** Adding a new exercise or a new timeslot requires no changes to services or repositories — just data.
- **LSP.** Every repository subclass is a legitimate substitute for `InMemoryRepository<T>` with stronger, not weaker, query contracts.
- **ISP.** Services expose small, focused public interfaces; nothing is forced to depend on methods it does not use.
- **DIP.** `Main` and the UI layer depend on services, never directly on repositories or the `DataSeeder` (apart from the composition step in `AppContext`).

---

## 7. Running the Program

### Build
```
mvn clean package
```
Produces `target/flc-booking-system.jar`.

### Run
```
java -jar target/flc-booking-system.jar
```
A menu-driven console opens with the seeded data already loaded (5 exercises, 10 members, 48 lessons, 39 bookings, 23 reviews).

### Menu options
1. View timetable by day (Saturday / Sunday)
2. View timetable by exercise name
3. View timetable by weekend number
4. Book a lesson
5. Change an existing booking
6. Cancel a booking
7. List active bookings for a member
8. Add a review for a lesson I attended
9. View reviews for a lesson
10. **Report**: members per lesson per day + average rating
11. **Report**: highest-income exercise
12. List all members
13. List all exercise types
0. Exit

---

## 8. Version Control

Development was tracked with Git. Representative commits (chronological):

```
chore: initial Maven scaffold
feat(model): add Day, Timeslot, Rating enums
feat(model): add Exercise, Member, Lesson, Booking, Review entities
feat(exception): add business-rule exceptions
feat(repository): add generic InMemoryRepository and subclasses
feat(service): add TimetableService with by-day/by-exercise lookups
feat(service): add BookingService with conflict detection
feat(service): add ReviewService with attendance and duplicate checks
feat(service): add ReportService with attendance and income aggregates
feat(util): seed 8 weekends, 10 members, 20+ reviews
feat(ui): add console menu, AppContext, ConsolePrinter
test: add JUnit tests for model, services, and seeded integration (63 tests)
refactor: push capacity invariant into Lesson; centralise conflict check
refactor: convert report DTOs to Java 17 records
docs: add PlantUML class diagram and design report
```

Snapshots of the commit log are inserted in the PDF submission.

---

## 9. Conclusion

The implemented system satisfies every functional requirement in the brief: members-by-lesson bookings, timetable views by day or exercise, booking changes guarded by capacity and time-conflict checks, attended-only review submission, and both required aggregate reports. The code is organised for readability and future extension, and is verified by 63 JUnit tests covering the domain invariants, service logic, and the seeded dataset end-to-end.
