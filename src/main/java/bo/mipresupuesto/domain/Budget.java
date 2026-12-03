package bo.mipresupuesto.domain;

import java.math.BigDecimal;

public record Budget(Category category, BigDecimal amount) {
    public Budget {
        if (category == null || amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("El presupuesto debe ser mayor que cero y tener una categoría válida.");
        }
    }
}
