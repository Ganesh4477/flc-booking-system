# Furzefield Leisure Centre Booking System

Individual coursework for 7COM1025 Programming for Software Engineers (2025/26).

A self-contained Java 17 console application that manages group-exercise lesson
bookings for the Furzefield Leisure Centre. Built with Maven and tested with
JUnit 5.

## Build

```
mvn clean package
```

This produces `target/flc-booking-system.jar` (executable JAR) and runs all
tests.

## Run

```
java -jar target/flc-booking-system.jar
```

A menu opens, with sample data pre-loaded:
- 5 exercise types (Yoga, Zumba, Aquacise, Box Fit, Body Blitz)
- 10 members
- 48 lessons (8 weekends × 2 days × 3 timeslots)
- ~39 bookings and 23 reviews

## Test

```
mvn test
```

63 tests across 8 test classes verify capacity rules, time-conflict detection,
change-booking semantics, attendance-required reviews, rating boundaries, and
the two aggregate reports.

## Project layout

```
src/main/java/com/flc/
├── model         Entities + enums
├── exception     Business-rule exceptions
├── repository    Generic in-memory repository + per-entity repositories
├── service       Timetable, Booking, Review, Report services
├── util          DataSeeder
└── ui            Main, AppContext, ConsolePrinter

src/test/java/com/flc/
├── model         Entity unit tests
├── service       Service unit tests
└── util          DataSeeder integration test

docs/
├── class-diagram.puml   PlantUML source of the UML class diagram
└── REPORT.md            Design & implementation report
```
