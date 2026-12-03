package bo.mipresupuesto.adapters;

import bo.mipresupuesto.application.ExpenseRepository;
import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Expense;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryExpenseRepository implements ExpenseRepository {
    private final Map<Category, Budget> budgets = new EnumMap<>(Category.class);
    private final List<Expense> expenses = new ArrayList<>();

    @Override
    public void saveBudget(Budget budget) {
        budgets.put(budget.category(), budget);
    }

    @Override
    public Optional<Budget> findBudget(Category category) {
        return Optional.ofNullable(budgets.get(category));
    }

    @Override
    public void saveExpense(Expense expense) {
        expenses.add(expense);
    }

    @Override
    public List<Expense> findExpenses(YearMonth month, Category category) {
        return expenses.stream().filter(expense -> YearMonth.from(expense.date()).equals(month))
                .filter(expense -> category == null || expense.category() == category).toList();
    }
}
