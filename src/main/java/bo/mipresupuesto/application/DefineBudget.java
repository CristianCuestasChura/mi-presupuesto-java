package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;

public final class DefineBudget {
    private final ExpenseRepository repository;

    public DefineBudget(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Dto.BudgetOutput execute(Dto.BudgetInput input) {
        Budget budget = new Budget(Category.parse(input.category()), input.amount());
        repository.saveBudget(budget);
        return new Dto.BudgetOutput(budget.category().name(), budget.amount());
    }
}
