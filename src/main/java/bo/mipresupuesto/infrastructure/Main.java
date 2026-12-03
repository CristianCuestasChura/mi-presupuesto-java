package bo.mipresupuesto.infrastructure;

import bo.mipresupuesto.adapters.ConsoleController;
import bo.mipresupuesto.adapters.ExpensePresenter;
import bo.mipresupuesto.adapters.InMemoryExpenseRepository;
import bo.mipresupuesto.adapters.RestExpenseController;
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
import java.util.Arrays;
import java.util.Scanner;
import org.sqlite.SQLiteDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(proxyBeanMethods = false)
public class Main {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--web")) {
            SpringApplication.run(Main.class, Arrays.stream(args).filter(arg -> !arg.equals("--web"))
                    .toArray(String[]::new));
            return;
        }
        runConsole(args);
    }

    private static void runConsole(String[] args) {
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
            Components components = components(repository(memory, database));
            try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
                new ConsoleController(components.budget(), components.register(), components.list(),
                        components.summary(), components.presenter(), input, System.out, format).run();
            }
        } catch (IOException | IllegalStateException exception) {
            System.err.println("No se pudo iniciar el sistema: " + exception.getMessage());
        }
    }

    @Bean
    RestExpenseController restExpenseController(@Value("${app.memory:false}") boolean memory,
            @Value("${app.database:data/expenses.db}") String database) throws IOException {
        Components components = components(repository(memory, Path.of(database)));
        return new RestExpenseController(components.budget(), components.register(), components.list(),
                components.summary(), components.presenter());
    }

    private static ExpenseRepository repository(boolean memory, Path database) throws IOException {
        if (memory) {
            return new InMemoryExpenseRepository();
        }
        Path absolute = database.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        SQLiteDataSource source = new SQLiteDataSource();
        source.setUrl("jdbc:sqlite:" + absolute);
        return new SqliteExpenseRepository(source);
    }

    private static Components components(ExpenseRepository repository) {
        return new Components(new DefineBudget(repository), new RegisterExpense(repository, Clock.systemDefaultZone()),
                new ListExpenses(repository), new MonthlySummary(repository), new ExpensePresenter());
    }

    private record Components(DefineBudget budget, RegisterExpense register, ListExpenses list,
            MonthlySummary summary, ExpensePresenter presenter) {
    }
}
