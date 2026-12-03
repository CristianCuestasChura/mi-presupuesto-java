package bo.mipresupuesto.adapters;

import bo.mipresupuesto.application.Dto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.stream.Collectors;

public final class ExpensePresenter {
    public enum Format {
        TEXT, JSON
    }

    private final ObjectMapper mapper = new ObjectMapper();

    public String present(Object output, Format format) {
        if (format == Format.JSON) {
            try {
                return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException("No se pudo generar el formato JSON.", exception);
            }
        }
        return text(output);
    }

    private String text(Object output) {
        if (output instanceof Dto.BudgetOutput budget) {
            return "Presupuesto definido: " + budget.category() + " | Bs " + budget.budget();
        }
        if (output instanceof Dto.RegistrationOutput result) {
            return "Gasto registrado: " + text(result.expense()) + System.lineSeparator()
                    + "Total de la categoría: Bs " + result.total() + " | Presupuesto: "
                    + (result.budget() == null ? "No definido" : "Bs " + result.budget())
                    + (result.alert() == null ? "" : System.lineSeparator() + "ALERTA: " + result.alert());
        }
        if (output instanceof Dto.ExpenseOutput expense) {
            return expense.date() + " | " + expense.category() + " | Bs " + expense.amount()
                    + " | " + expense.description() + " | ID: " + expense.id();
        }
        if (output instanceof Dto.SummaryOutput summary) {
            return summary.category() + " | Gastado: Bs " + summary.total()
                    + " | Presupuesto: " + (summary.budget() == null ? "No definido" : "Bs " + summary.budget())
                    + " | Restante: " + (summary.remaining() == null ? "No aplica" : "Bs " + summary.remaining())
                    + " | " + summary.status();
        }
        if (output instanceof List<?> entries) {
            return entries.isEmpty() ? "No hay gastos para los filtros indicados."
                    : entries.stream().map(this::text).collect(Collectors.joining(System.lineSeparator()));
        }
        throw new IllegalArgumentException("Tipo de salida no admitido.");
    }
}
