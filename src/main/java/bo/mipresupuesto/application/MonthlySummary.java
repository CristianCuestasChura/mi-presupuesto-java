package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Policy;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;

public final class MonthlySummary {
    private final ExpenseRepository repository;

    public MonthlySummary(ExpenseRepository repository) {
        this.repository = repository;
    }

    public List<Dto.SummaryOutput> execute(Dto.SummaryInput input) {
        YearMonth month = YearMonth.parse(input.month());
        return Arrays.stream(Category.values()).map(category -> summarize(month, category)).toList();
    }

    private Dto.SummaryOutput summarize(YearMonth month, Category category) {
        BigDecimal total = ExpenseMapper.sum(repository.findExpenses(month, category));
        BigDecimal budget = repository.findBudget(category).map(Budget::amount).orElse(null);
        BigDecimal remaining = budget == null ? null : budget.subtract(total);
        return new Dto.SummaryOutput(category.name(), total, budget, remaining, Policy.status(total, budget).label());
    }
}
