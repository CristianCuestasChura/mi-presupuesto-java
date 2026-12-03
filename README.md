# MiPresupuesto

A personal expense tracker written in Java using Clean Architecture.

**Author:** Cristian Cuestas Chura

The Spanish-language console allows users to define monthly budgets, register expenses, list expenses by month and optional category, and view a monthly summary. Amounts are expressed in Bolivianos (Bs). No web server or database server is required.

## Requirements

- Java JDK 21 (reference version: Eclipse Temurin 21.0.6)
- Apache Maven 3.9.9 (reference version)
- Git (for cloning)
- Any editor; Visual Studio Code is optional.

Check your actual installed versions with `java -version`, `mvn -version`, and `git --version`. Maven must use the Java 21 JDK. The reference versions are recommended, not a claim about your local installation.

| Dependency or tool | Version | Purpose |
| --- | --- | --- |
| SQLite JDBC | 3.46.1.0 | Embedded persistent database |
| Jackson Databind | 2.17.2 | JSON presentation |
| JUnit Jupiter | 5.11.0 | Automated tests |
| ArchUnit | 1.3.0 | Dependency rule verification |
| Spotless Maven Plugin | 2.43.0 | Source whitespace formatting |
| Maven Checkstyle Plugin | 3.5.0 | Java linting |
| Maven Shade Plugin | 3.6.0 | Executable JAR packaging |

## Installation and execution

```sh
git clone https://github.com/CristianCuestasChura/mi-presupuesto-java.git
cd mi-presupuesto-java
mvn clean verify
java -jar target/mi-presupuesto-1.0.0.jar
```

Maven downloads all required dependencies automatically. No environment variables, credentials or database setup are required. The application creates the `data/expenses.db` file automatically and preserves expenses and budgets between executions. Database files are ignored by Git.

Optional startup arguments:

```sh
java -jar target/mi-presupuesto-1.0.0.jar --json
java -jar target/mi-presupuesto-1.0.0.jar --memory
java -jar target/mi-presupuesto-1.0.0.jar --db=data/demo.db
```

The memory option is intended for disposable demonstrations; data is not retained. By default, SQLite is used. Menu option 5 switches the output format between text and JSON.

## Business rules

- Expenses must be positive and must not exceed Bs 200.
- Valid categories: ALIMENTACION, TRANSPORTE, EDUCACION, SALUD, ENTRETENIMIENTO.
- Expense dates cannot be in the future. Enter dates as YYYY-MM-DD and months as YYYY-MM.
- Budgets must be positive and apply to every month; replacing a budget changes the budget used for all monthly summaries.
- At 74% or more of the budget, up to and including 100%, the status is CERCA DEL LÍMITE. Above 100%, it is EXCEDIDO. Both alerts still allow registration.
- Without a budget, registration has no alert and the summary shows SIN PRESUPUESTO.
- Below the threshold, the summary shows OK.
- A missing budget and its remaining amount are represented as null in JSON. An exceeded budget has a negative remaining amount.

All customized business constants are defined in the domain Policy class. Monetary calculations use BigDecimal.

## Example session

Use a date that is not in the future and the corresponding month (the following example uses June 2026).

| Menu option | Input | Expected result |
| --- | --- | --- |
| 1 | ALIMENTACION, 100 | Budget defined |
| 2 | 74, ALIMENTACION, 2026-06-01, Groceries | CERCA DEL LÍMITE |
| 2 | 30, ALIMENTACION, 2026-06-02, Lunch | EXCEDIDO; expense saved |
| 3 | 2026-06, ALIMENTACION | Two expenses in a fresh database |
| 4 | 2026-06 | Total 104, budget 100, remaining -4 |
| 5 | Toggle format | Subsequent outputs use JSON |
| 0 | Exit | Data remains available after restarting |

To test rejected inputs, try zero, a negative amount, 200.01, an unknown category or a future date.

## Automated checks

```sh
mvn test
mvn spotless:apply
mvn spotless:check
mvn checkstyle:check
mvn -Dtest=ArchitectureTest test
mvn clean verify
```

The test suite contains 16 use case tests, one SQLite integration test, two presenter tests and three ArchUnit rules. The integration test reopens the same temporary database and verifies persistence. The business tests use the in-memory repository.

Spotless normalizes trailing whitespace and final newlines. Checkstyle checks imports, tabs, braces, empty statements and multiple statements on a line. ArchUnit ensures the core depends only on Java and allowed inner packages.

## Architecture

```text
src/
  main/java/bo/mipresupuesto/
    domain/          Entities, category, status and business policy
    application/     Use cases, input/output DTOs, repository interface
    adapters/        In-memory and SQLite repositories, console, presenter
    infrastructure/  Main composition root, SQLite DataSource setup
  test/java/bo/mipresupuesto/
config/              Checkstyle configuration
docs/                Architecture and evidence guide
.github/workflows/   Continuous integration
```

```mermaid
flowchart TD
    Infrastructure --> Adapters
    Infrastructure --> Application
    Adapters --> Application
    Adapters --> Domain
    Application --> Domain
```

Arrows indicate source-code dependencies. Domain and application do not depend on frameworks, UI or database drivers. The application defines the repository port; adapters implement it. The Main class is the only production composition root.

## Continuous integration

GitHub Actions is configured to run business and integration tests, formatting and lint checks, ArchUnit, and executable packaging on pushes and pull requests. Inspect the Actions tab for the actual result.

## Documentation references

- [Java 21 documentation](https://docs.oracle.com/en/java/javase/21/)
- [Maven documentation](https://maven.apache.org/guides/)
- [SQLite documentation](https://www.sqlite.org/docs.html)
- [SQLite JDBC](https://github.com/xerial/sqlite-jdbc)
- [JUnit 5 user guide](https://junit.org/junit5/docs/5.11.0/user-guide/)
- [ArchUnit user guide](https://www.archunit.org/userguide/html/000_Index.html)
- [Spotless for Maven](https://github.com/diffplug/spotless/tree/main/plugin-maven)
- [Maven Checkstyle Plugin](https://maven.apache.org/plugins/maven-checkstyle-plugin/)
- [Jackson Databind](https://github.com/FasterXML/jackson-databind)
- [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [GitHub Actions documentation](https://docs.github.com/en/actions)
