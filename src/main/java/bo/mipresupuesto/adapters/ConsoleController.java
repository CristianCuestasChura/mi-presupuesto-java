package bo.mipresupuesto.adapters;

import bo.mipresupuesto.application.DefineBudget;
import bo.mipresupuesto.application.Dto;
import bo.mipresupuesto.application.ListExpenses;
import bo.mipresupuesto.application.MonthlySummary;
import bo.mipresupuesto.application.RegisterExpense;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Policy;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class ConsoleController {
    private final DefineBudget defineBudget;
    private final RegisterExpense registerExpense;
    private final ListExpenses listExpenses;
    private final MonthlySummary monthlySummary;
    private final ExpensePresenter presenter;
    private final Scanner input;
    private final PrintStream out;
    private ExpensePresenter.Format format;

    public ConsoleController(DefineBudget defineBudget, RegisterExpense registerExpense, ListExpenses listExpenses,
            MonthlySummary monthlySummary, ExpensePresenter presenter, Scanner input, PrintStream out,
            ExpensePresenter.Format format) {
        this.defineBudget = defineBudget;
        this.registerExpense = registerExpense;
        this.listExpenses = listExpenses;
        this.monthlySummary = monthlySummary;
        this.presenter = presenter;
        this.input = input;
        this.out = out;
        this.format = format;
    }

    public void run() {
        out.println("========================================");
        out.println("            MI PRESUPUESTO");
        out.println("Autor: Cristian Cuestas Chura");
        out.println("Umbral de alerta: " + Policy.ALERT_PERCENT + "% | Máximo por gasto: Bs " + Policy.MAX_EXPENSE);
        out.println("Categorías: " + Arrays.toString(Category.values()));
        while (true) {
            out.println();
            out.println("1. Definir presupuesto");
            out.println("2. Registrar gasto");
            out.println("3. Listar gastos");
            out.println("4. Resumen mensual");
            out.println("5. Cambiar formato (actual: " + format + ")");
            out.println("0. Salir");
            try {
                switch (ask("Seleccione una opción: ")) {
                    case "1" -> show(defineBudget.execute(new Dto.BudgetInput(
                            ask("Categoría: "), amount("Presupuesto (Bs): "))));
                    case "2" -> show(registerExpense.execute(new Dto.ExpenseInput(
                            amount("Monto (Bs): "), ask("Categoría: "), ask("Fecha (AAAA-MM-DD): "),
                            ask("Descripción: "))));
                    case "3" -> show(listExpenses.execute(new Dto.ListInput(
                            ask("Mes (AAAA-MM): "), ask("Categoría (vacío para todas): "))));
                    case "4" -> show(monthlySummary.execute(new Dto.SummaryInput(ask("Mes (AAAA-MM): "))));
                    case "5" -> toggle();
                    case "0" -> {
                        out.println("Hasta luego.");
                        return;
                    }
                    default -> out.println("Opción inválida.");
                }
            } catch (NumberFormatException exception) {
                out.println("Error: introduce un monto numérico válido (por ejemplo, 25.50).");
            } catch (DateTimeException exception) {
                out.println("Error: fecha o mes inválido. Usa AAAA-MM-DD o AAAA-MM.");
            } catch (IllegalArgumentException | IllegalStateException exception) {
                out.println("Error: " + exception.getMessage());
            } catch (NoSuchElementException exception) {
                out.println("Entrada finalizada.");
                return;
            }
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        return input.nextLine().trim();
    }

    private BigDecimal amount(String prompt) {
        return new BigDecimal(ask(prompt).replace(',', '.'));
    }

    private void toggle() {
        format = format == ExpensePresenter.Format.TEXT ? ExpensePresenter.Format.JSON : ExpensePresenter.Format.TEXT;
        out.println("Formato seleccionado: " + format);
    }

    private void show(Object result) {
        out.println(presenter.present(result, format));
    }
}
