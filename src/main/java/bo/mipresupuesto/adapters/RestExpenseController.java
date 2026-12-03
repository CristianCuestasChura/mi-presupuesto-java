package bo.mipresupuesto.adapters;

import bo.mipresupuesto.application.DefineBudget;
import bo.mipresupuesto.application.Dto;
import bo.mipresupuesto.application.ListExpenses;
import bo.mipresupuesto.application.MonthlySummary;
import bo.mipresupuesto.application.RegisterExpense;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Policy;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public final class RestExpenseController {
    private final DefineBudget budget;
    private final RegisterExpense register;
    private final ListExpenses list;
    private final MonthlySummary summary;
    private final ExpensePresenter presenter;

    public RestExpenseController(DefineBudget budget, RegisterExpense register, ListExpenses list,
            MonthlySummary summary, ExpensePresenter presenter) {
        this.budget = budget;
        this.register = register;
        this.list = list;
        this.summary = summary;
        this.presenter = presenter;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        return Map.of("categories", Arrays.stream(Category.values()).map(Enum::name).toList(),
                "alertPercent", Policy.ALERT_PERCENT, "maxExpense", Policy.MAX_EXPENSE,
                "author", "Cristian Cuestas Chura", "today", LocalDate.now().toString());
    }

    @PostMapping("/budgets")
    public synchronized ResponseEntity<String> define(@RequestBody Dto.BudgetInput input,
            @RequestParam(name = "format", defaultValue = "json") String format) {
        ExpensePresenter.Format selected = format(format);
        return output(budget.execute(input), selected, HttpStatus.OK);
    }

    @PostMapping("/expenses")
    public synchronized ResponseEntity<String> add(@RequestBody Dto.ExpenseInput input,
            @RequestParam(name = "format", defaultValue = "json") String format) {
        ExpensePresenter.Format selected = format(format);
        if (input.date() == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        return output(register.execute(input), selected, HttpStatus.CREATED);
    }

    @GetMapping("/expenses")
    public synchronized ResponseEntity<String> expenses(@RequestParam("month") String month,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "format", defaultValue = "json") String format) {
        return output(list.execute(new Dto.ListInput(month, category)), format(format), HttpStatus.OK);
    }

    @GetMapping("/summary")
    public synchronized ResponseEntity<String> monthly(@RequestParam("month") String month,
            @RequestParam(name = "format", defaultValue = "json") String format) {
        return output(summary.execute(new Dto.SummaryInput(month)), format(format), HttpStatus.OK);
    }

    private ExpensePresenter.Format format(String value) {
        if ("text".equalsIgnoreCase(value)) {
            return ExpensePresenter.Format.TEXT;
        }
        if ("json".equalsIgnoreCase(value)) {
            return ExpensePresenter.Format.JSON;
        }
        throw new IllegalArgumentException("Formato inválido: use text o json.");
    }

    private ResponseEntity<String> output(Object value, ExpensePresenter.Format format, HttpStatus status) {
        MediaType type = format == ExpensePresenter.Format.JSON ? MediaType.APPLICATION_JSON
                : MediaType.parseMediaType("text/plain;charset=UTF-8");
        return ResponseEntity.status(status).contentType(type).body(presenter.present(value, format));
    }

    @ExceptionHandler({IllegalArgumentException.class, DateTimeException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> badInput(Exception exception) {
        String message = exception instanceof DateTimeException ? "Fecha o mes inválido."
                : exception instanceof HttpMessageNotReadableException ? "Datos de entrada inválidos."
                : exception.getMessage();
        return ResponseEntity.badRequest().body(Map.of("error", message == null ? "Entrada inválida." : message));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> storageError(IllegalStateException exception) {
        return ResponseEntity.internalServerError().body(Map.of("error", exception.getMessage()));
    }
}
