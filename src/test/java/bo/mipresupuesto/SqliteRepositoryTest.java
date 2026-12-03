package bo.mipresupuesto;

import bo.mipresupuesto.adapters.SqliteExpenseRepository;
import bo.mipresupuesto.application.DefineBudget;
import bo.mipresupuesto.application.Dto;
import bo.mipresupuesto.application.ListExpenses;
import bo.mipresupuesto.application.MonthlySummary;
import bo.mipresupuesto.application.RegisterExpense;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteDataSource;

class SqliteRepositoryTest {
    @TempDir
    Path directory;

    private SqliteExpenseRepository open(Path file) {
        SQLiteDataSource source = new SQLiteDataSource();
        source.setUrl("jdbc:sqlite:" + file);
        return new SqliteExpenseRepository(source);
    }

    @Test
    void persistsBudgetsAndExpensesAcrossRepositoryInstances() {
        Path file = directory.resolve("expenses.db");
        var repository = open(file);
        new DefineBudget(repository).execute(new Dto.BudgetInput("SALUD", new BigDecimal("100")));
        var clock = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
        new RegisterExpense(repository, clock).execute(new Dto.ExpenseInput(
                new BigDecimal("74.50"), "SALUD", "2026-06-01", "Medication"));
        var reopened = open(file);
        var expenses = new ListExpenses(reopened).execute(new Dto.ListInput("2026-06", "SALUD"));
        Assertions.assertEquals(1, expenses.size());
        Assertions.assertEquals(new BigDecimal("74.50"), expenses.getFirst().amount());
        var entry = new MonthlySummary(reopened).execute(new Dto.SummaryInput("2026-06")).stream()
                .filter(row -> row.category().equals("SALUD")).findFirst().orElseThrow();
        Assertions.assertEquals(new BigDecimal("100"), entry.budget());
        Assertions.assertEquals("CERCA DEL LÍMITE", entry.status());
        new DefineBudget(reopened).execute(new Dto.BudgetInput("SALUD", new BigDecimal("200")));
        Assertions.assertEquals(new BigDecimal("200"),
                new MonthlySummary(open(file)).execute(new Dto.SummaryInput("2026-06")).stream()
                        .filter(row -> row.category().equals("SALUD")).findFirst().orElseThrow().budget());
    }
}
