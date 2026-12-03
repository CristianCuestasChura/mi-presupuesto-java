package bo.mipresupuesto.adapters;

import bo.mipresupuesto.application.ExpenseRepository;
import bo.mipresupuesto.domain.Budget;
import bo.mipresupuesto.domain.Category;
import bo.mipresupuesto.domain.Expense;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public final class SqliteExpenseRepository implements ExpenseRepository {
    private final DataSource source;

    public SqliteExpenseRepository(DataSource source) {
        this.source = source;
        initialize();
    }

    private void initialize() {
        try (Connection connection = source.getConnection();
                var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS budgets (category TEXT PRIMARY KEY, amount TEXT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS expenses (id TEXT PRIMARY KEY, amount TEXT NOT NULL, "
                    + "category TEXT NOT NULL, date TEXT NOT NULL, description TEXT NOT NULL)");
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public void saveBudget(Budget budget) {
        String sql = "INSERT INTO budgets(category, amount) VALUES (?, ?) "
                + "ON CONFLICT(category) DO UPDATE SET amount = excluded.amount";
        try (Connection connection = source.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, budget.category().name());
            statement.setString(2, budget.amount().toPlainString());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public Optional<Budget> findBudget(Category category) {
        try (Connection connection = source.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT amount FROM budgets WHERE category = ?")) {
            statement.setString(1, category.name());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(new Budget(category, new BigDecimal(result.getString("amount"))))
                        : Optional.empty();
            }
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public void saveExpense(Expense expense) {
        String sql = "INSERT INTO expenses(id, amount, category, date, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = source.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, expense.id().toString());
            statement.setString(2, expense.amount().toPlainString());
            statement.setString(3, expense.category().name());
            statement.setString(4, expense.date().toString());
            statement.setString(5, expense.description());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public List<Expense> findExpenses(YearMonth month, Category category) {
        String sql = "SELECT id, amount, category, date, description FROM expenses WHERE date >= ? AND date < ?"
                + (category == null ? "" : " AND category = ?") + " ORDER BY date, id";
        try (Connection connection = source.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month.atDay(1).toString());
            statement.setString(2, month.plusMonths(1).atDay(1).toString());
            if (category != null) {
                statement.setString(3, category.name());
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Expense> expenses = new ArrayList<>();
                while (result.next()) {
                    expenses.add(new Expense(UUID.fromString(result.getString("id")),
                            new BigDecimal(result.getString("amount")), Category.valueOf(result.getString("category")),
                            LocalDate.parse(result.getString("date")), result.getString("description")));
                }
                return List.copyOf(expenses);
            }
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    private IllegalStateException failure(SQLException cause) {
        return new IllegalStateException("No se pudo acceder al almacenamiento de gastos.", cause);
    }
}
