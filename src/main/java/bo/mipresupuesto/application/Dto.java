package bo.mipresupuesto.application;

import java.math.BigDecimal;

public final class Dto {
    private Dto() {
    }

    public record BudgetInput(String category, BigDecimal amount) {
    }

    public record BudgetOutput(String category, BigDecimal budget) {
    }

    public record ExpenseInput(BigDecimal amount, String category, String date, String description) {
    }

    public record ExpenseOutput(String id, BigDecimal amount, String category, String date, String description) {
    }

    public record RegistrationOutput(ExpenseOutput expense, BigDecimal total, BigDecimal budget, String alert) {
    }

    public record ListInput(String month, String category) {
    }

    public record SummaryInput(String month) {
    }

    public record SummaryOutput(String category, BigDecimal total, BigDecimal budget, BigDecimal remaining,
            String status) {
    }
}
