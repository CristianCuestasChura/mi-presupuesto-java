package bo.mipresupuesto.domain;

import java.math.BigDecimal;

public final class Policy {
    public static final int ALERT_PERCENT = 74;
    public static final BigDecimal MAX_EXPENSE = new BigDecimal("200");

    private Policy() {
    }

    public static Status status(BigDecimal spent, BigDecimal budget) {
        if (budget == null) {
            return Status.SIN_PRESUPUESTO;
        }
        if (spent.compareTo(budget) > 0) {
            return Status.EXCEDIDO;
        }
        BigDecimal threshold = budget.multiply(BigDecimal.valueOf(ALERT_PERCENT)).movePointLeft(2);
        return spent.compareTo(threshold) >= 0 ? Status.CERCA_DEL_LIMITE : Status.OK;
    }
}
