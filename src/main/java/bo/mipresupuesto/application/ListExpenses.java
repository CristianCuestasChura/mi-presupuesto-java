package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Category;
import java.time.YearMonth;
import java.util.List;

public final class ListExpenses {
    private final ExpenseRepository repository;

    public ListExpenses(ExpenseRepository repository) {
        this.repository = repository;
    }

    public List<Dto.ExpenseOutput> execute(Dto.ListInput input) {
        Category category = input.category() == null || input.category().isBlank()
                ? null : Category.parse(input.category());
        return repository.findExpenses(YearMonth.parse(input.month()), category).stream()
                .map(ExpenseMapper::output).toList();
    }
}
