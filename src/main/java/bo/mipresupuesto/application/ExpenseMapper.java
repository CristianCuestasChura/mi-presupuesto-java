package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Expense;
import java.math.BigDecimal;
import java.util.List;

final class ExpenseMapper {
    private ExpenseMapper() {
    }

    static Dto.ExpenseOutput output(Expense expense) {
        return new Dto.ExpenseOutput(expense.id().toString(), expense.amount(), expense.category().name(),
                expense.date().toString(), expense.description());
    }

    static BigDecimal sum(List<Expense> expenses) {
        return expenses.stream().map(Expense::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
