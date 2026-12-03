package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Expense;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository {
    void saveBudget(Budget budget);

    Optional<Budget> findBudget(Category category);

    void saveExpense(Expense expense);

    List<Expense> findExpenses(YearMonth month, Category category);
}
