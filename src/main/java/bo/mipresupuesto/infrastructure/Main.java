package bo.mipresupuesto.infrastructure;

import bo.mipresupuesto.adapters.ConsoleController;
import bo.mipresupuesto.adapters.ExpensePresenter;
import bo.mipresupuesto.adapters.InMemoryExpenseRepository;
import bo.mipresupuesto.adapters.SqliteExpenseRepository;
import bo.mipresupuesto.application.DefineBudget;
import bo.mipresupuesto.application.ExpenseRepository;
import bo.mipresupuesto.application.ListExpenses;
import bo.mipresupuesto.application.MonthlySummary;
import bo.mipresupuesto.application.RegisterExpense;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;
import org.sqlite.SQLiteDataSource;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        boolean memory = false;
        ExpensePresenter.Format format = ExpensePresenter.Format.TEXT;
        Path database = Path.of("data", "expenses.db");
        for (String arg : args) {
            if (arg.equals("--memory")) {
                memory = true;
            } else if (arg.equals("--json")) {
                format = ExpensePresenter.Format.JSON;
            } else if (arg.startsWith("--db=")) {
                database = Path.of(arg.substring(5));
            } else {
                System.err.println("Opción desconocida: " + arg);
                return;
            }
        }
        try {
            ExpenseRepository repository;
            if (memory) {
                repository = new InMemoryExpenseRepository();
            } else {
                Path absolute = database.toAbsolutePath();
                Files.createDirectories(absolute.getParent());
                SQLiteDataSource source = new SQLiteDataSource();
                source.setUrl("jdbc:sqlite:" + absolute);
                repository = new SqliteExpenseRepository(source);
            }
            try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
                new ConsoleController(new DefineBudget(repository), new RegisterExpense(repository, Clock.systemDefaultZone()),
                        new ListExpenses(repository), new MonthlySummary(repository), new ExpensePresenter(), input,
                        System.out, format).run();
            }
        } catch (IOException | IllegalStateException exception) {
            System.err.println("No se pudo iniciar el sistema: " + exception.getMessage());
        }
    }
}
