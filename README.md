# SWE431 Course Registration

A small course registration system in Java, verified with JUnit 5. This is the SWE431 JUnit 5 group project.

## What it does

Students register for courses. The system checks the student ID and course code, whether the student and course exist, whether the student is active and has the prerequisites, whether the student stays within 18 enrolled credits (each course has a credit value, 3 by default), and whether the student is already registered. A free seat means the student is enrolled, and a full course means the student goes on a waitlist. An enrolled student can withdraw, and the first student on the waitlist is then promoted.

## Requirements

- Java 17
- Maven

## How to run

1. Download the project from GitHub (Code, then Download ZIP) and unzip it.
2. Open a terminal in the project folder, the one that contains `pom.xml`.
3. Run:

```
mvn test
```

Maven compiles the code and runs the whole JUnit suite. At the end it should report 32 tests run with 0 failures.

## Coverage report

`mvn test` also writes the JaCoCo coverage report. Open `target/site/jacoco/index.html` in a browser.

## Project layout

- `src/main/java/com/swe431/registration/` - the system (`RegistrationSystem`, `Validator`, `Student`, `Course`, and the small helper classes)
- `src/test/java/com/swe431/registration/RegistrationTest.java` - all JUnit tests, in one section per member
- `docs/decision-table.md` - the enrollment decision table, and the basis paths of `enroll()` mapped to tests
- `docs/CFG-enroll.svg` - the control-flow graph of `enroll()`

## Test sections

| Member | Area |
|---|---|
| 1 Roughaye | Student ID and course code validation |
| 2 Elif | Enrollment eligibility, prerequisites and credit limit |
| 3 Rayan | Course capacity and duplicate enrollment |
| 4 Tabarak | Course withdrawal |
| 5 Najwa | Waitlist and promotion |

## Known limits

Things the tests do not cover:

- A student who dropped a course can register for it again.
- A student on the waitlist cannot withdraw (only an enrolled student can).
- A student promoted from the waitlist is not checked against the credit limit again.
- A badly formatted ID or course code passed straight to `enroll()` is rejected, but the tests check the format through `Validator` only.
