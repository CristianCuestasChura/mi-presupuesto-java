package bo.mipresupuesto.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Expense(UUID id, BigDecimal amount, Category category, LocalDate date, String description) {
    public Expense {
        if (id == null || category == null || date == null) {
            throw new IllegalArgumentException("Identificador, categoría y fecha son obligatorios.");
        }
        if (amount == null || amount.signum() <= 0 || amount.compareTo(Policy.MAX_EXPENSE) > 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero y no superar Bs "
                    + Policy.MAX_EXPENSE.toPlainString() + ".");
        }
        if (description == null) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
    }

    public static Expense register(BigDecimal amount, Category category, LocalDate date,
            String description, LocalDate today) {
        if (date == null || date.isAfter(today)) {
            throw new IllegalArgumentException("La fecha del gasto no puede ser futura.");
        }
        return new Expense(UUID.randomUUID(), amount, category, date, description);
    }
}
