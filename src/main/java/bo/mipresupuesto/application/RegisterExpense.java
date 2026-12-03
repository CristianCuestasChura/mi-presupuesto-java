package bo.mipresupuesto.application;

import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Expense;
import bo.mipresupuesto.domain.Policy;
import bo.mipresupuesto.domain.Status;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

public final class RegisterExpense {
    private final ExpenseRepository repository;
    private final Clock clock;

    public RegisterExpense(ExpenseRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Dto.RegistrationOutput execute(Dto.ExpenseInput input) {
        Expense expense = Expense.register(input.amount(), Category.parse(input.category()),
                LocalDate.parse(input.date()), input.description(), LocalDate.now(clock));
        BigDecimal total = ExpenseMapper.sum(repository.findExpenses(YearMonth.from(expense.date()),
                expense.category())).add(expense.amount());
        BigDecimal budget = repository.findBudget(expense.category()).map(Budget::amount).orElse(null);
        Status status = Policy.status(total, budget);
        repository.saveExpense(expense);
        String alert = status == Status.CERCA_DEL_LIMITE || status == Status.EXCEDIDO ? status.label() : null;
        return new Dto.RegistrationOutput(ExpenseMapper.output(expense), total, budget, alert);
    }
}
