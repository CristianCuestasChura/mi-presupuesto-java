package bo.mipresupuesto.domain;

import java.util.Locale;

public enum Category {
    ALIMENTACION, TRANSPORTE, EDUCACION, SALUD, ENTRETENIMIENTO;

    public static Category parse(String value) {
        if (value != null) {
            try {
                return valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                // Report a business error rather than an enum exception.
            }
        }
        throw new IllegalArgumentException("Categoría inexistente.");
    }
}
