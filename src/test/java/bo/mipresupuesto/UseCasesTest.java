package bo.mipresupuesto;

import bo.mipresupuesto.adapters.InMemoryExpenseRepository;
import bo.mipresupuesto.application.DefineBudget;
import bo.mipresupuesto.application.Dto;
import bo.mipresupuesto.application.ListExpenses;
import bo.mipresupuesto.application.MonthlySummary;
import bo.mipresupuesto.application.RegisterExpense;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

class UseCasesTest {
    private RegisterExpense register;
    private DefineBudget budget;
    private ListExpenses list;
    private MonthlySummary summary;

    @BeforeEach
    void setup() {
        var repository = new InMemoryExpenseRepository();
        var clock = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
        register = new RegisterExpense(repository, clock);
        budget = new DefineBudget(repository);
        list = new ListExpenses(repository);
        summary = new MonthlySummary(repository);
    }

    private BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private Dto.RegistrationOutput add(String amount, String category, String date) {
        return register.execute(new Dto.ExpenseInput(money(amount), category, date, "Test expense"));
    }

    private void setBudget(String amount) {
        budget.execute(new Dto.BudgetInput("ALIMENTACION", money(amount)));
    }

    private Dto.SummaryOutput food(String month) {
        return summary.execute(new Dto.SummaryInput(month)).stream()
                .filter(entry -> entry.category().equals("ALIMENTACION")).findFirst().orElseThrow();
    }

    @Test
    void rejectsZeroAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> add("0", "ALIMENTACION", "2026-06-01"));
    }

    @Test
    void rejectsNegativeAmount() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> add("-1", "ALIMENTACION", "2026-06-01"));
    }

    @Test
    void rejectsAmountAboveMaximum() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> add("200.01", "ALIMENTACION", "2026-06-01"));
    }

    @Test
    void acceptsExactMaximum() {
        Assertions.assertEquals(money("200"), add("200", "ALIMENTACION", "2026-06-01").expense().amount());
    }

    @Test
    void rejectsUnknownCategory() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> add("10", "INVALIDA", "2026-06-01"));
    }

    @Test
    void rejectsFutureDate() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> add("10", "ALIMENTACION", "2026-06-16"));
    }

    @Test
    void acceptsCurrentDate() {
        Assertions.assertEquals("2026-06-15", add("10", "ALIMENTACION", "2026-06-15").expense().date());
    }

    @Test
    void rejectsNonPositiveBudget() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> setBudget("0"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> setBudget("-1"));
    }

    @Test
    void belowThresholdHasNoAlert() {
        setBudget("100");
        Assertions.assertNull(add("73.99", "ALIMENTACION", "2026-06-01").alert());
        Assertions.assertEquals("OK", food("2026-06").status());
    }

    @Test
    void exactThresholdTriggersAlertAndPersistsExpense() {
        setBudget("100");
        add("40", "ALIMENTACION", "2026-06-01");
        var result = add("34", "ALIMENTACION", "2026-06-02");
        Assertions.assertEquals("CERCA DEL LÍMITE", result.alert());
        Assertions.assertEquals(money("74"), result.total());
        Assertions.assertEquals(2, list.execute(new Dto.ListInput("2026-06", null)).size());
    }

    @Test
    void exactBudgetIsNotExceeded() {
        setBudget("100");
        Assertions.assertEquals("CERCA DEL LÍMITE", add("100", "ALIMENTACION", "2026-06-01").alert());
    }

    @Test
    void exceededBudgetStillRecordsExpense() {
        setBudget("100");
        add("80", "ALIMENTACION", "2026-06-01");
        Assertions.assertEquals("EXCEDIDO", add("30", "ALIMENTACION", "2026-06-02").alert());
        Assertions.assertEquals(money("-10"), food("2026-06").remaining());
        Assertions.assertEquals("EXCEDIDO", food("2026-06").status());
        Assertions.assertEquals(2, list.execute(new Dto.ListInput("2026-06", null)).size());
    }

    @Test
    void unbudgetedExpenseHasNoAlert() {
        Assertions.assertNull(add("10", "ALIMENTACION", "2026-06-01").alert());
        Assertions.assertEquals("SIN PRESUPUESTO", food("2026-06").status());
        Assertions.assertNull(food("2026-06").remaining());
    }

    @Test
    void listingFiltersMonthAndCategory() {
        add("10", "ALIMENTACION", "2026-05-01");
        add("20", "ALIMENTACION", "2026-06-01");
        add("30", "SALUD", "2026-06-01");
        Assertions.assertEquals(2, list.execute(new Dto.ListInput("2026-06", "")).size());
        Assertions.assertEquals(1, list.execute(new Dto.ListInput("2026-06", "ALIMENTACION")).size());
        Assertions.assertEquals(money("20"), food("2026-06").total());
    }

    @Test
    void budgetAppliesToEveryMonthAndCanBeChanged() {
        setBudget("100");
        add("80", "ALIMENTACION", "2026-05-01");
        Assertions.assertNull(add("30", "ALIMENTACION", "2026-06-01").alert());
        setBudget("200");
        Assertions.assertEquals(money("200"), food("2026-05").budget());
        Assertions.assertEquals(money("170"), food("2026-06").remaining());
    }

    @Test
    void summaryIncludesAllFiveCategories() {
        Assertions.assertEquals(5, summary.execute(new Dto.SummaryInput("2026-06")).size());
    }
}
