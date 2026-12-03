# Architecture notes

## Domain

Expense validates the amount and category; its registration factory validates dates against a supplied current date. Budget validates positive amounts. Policy calculates the alert status from the accumulated amount and budget, using the personalized constants. Category defines the five permitted categories.

## Application

DefineBudget, RegisterExpense, ListExpenses and MonthlySummary orchestrate the domain rules through ExpenseRepository. Dto contains immutable records for input and output. RegisterExpense accepts an injected Clock and aggregates expenses for the month of the expense, not the current month.

## Adapters

InMemoryExpenseRepository implements the port for unit tests and optional demonstrations. SqliteExpenseRepository implements persistence through a JDBC DataSource; decimal amounts are stored as text to avoid binary rounding. ConsoleController translates inputs into DTOs. ExpensePresenter renders the use case outputs in text or JSON. RestExpenseController maps HTTP requests to the same DTOs and use cases, delegates presentation, and converts errors into HTTP responses.

## Infrastructure

Main creates the DataSource, repository, use cases, presenter and console or REST controller in one place. It starts Spring Boot only in web mode; static assets are served from resources/static. It selects SQLite by default and can select the in-memory adapter by configuration.

The dependency rule points inward. ArchitectureTest checks domain and application dependencies automatically with ArchUnit.

## Limitations

The program is a local, single-user application with console and browser interfaces. The web adapter serializes its requests within one process; run only one application process against the database. It does not implement simultaneous multi-process registration, authentication, currency conversion or network services because those are not part of the practice.
