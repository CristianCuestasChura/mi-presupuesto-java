package bo.mipresupuesto;

import bo.mipresupuesto.adapters.ExpensePresenter;
import bo.mipresupuesto.application.Dto;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PresenterTest {
    @Test
    void rendersReadableText() {
        String text = new ExpensePresenter().present(
                new Dto.BudgetOutput("SALUD", new BigDecimal("100")), ExpensePresenter.Format.TEXT);
        Assertions.assertTrue(text.contains("SALUD"));
        Assertions.assertTrue(text.contains("Bs 100"));
    }

    @Test
    void rendersValidJson() throws Exception {
        String json = new ExpensePresenter().present(
                new Dto.BudgetOutput("SALUD", new BigDecimal("100")), ExpensePresenter.Format.JSON);
        var tree = new ObjectMapper().readTree(json);
        Assertions.assertEquals("SALUD", tree.get("category").asText());
        Assertions.assertEquals(100, tree.get("budget").asInt());
    }
}
