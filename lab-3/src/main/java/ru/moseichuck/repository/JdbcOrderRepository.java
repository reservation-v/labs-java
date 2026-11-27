package ru.moseichuck.repository;

import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.stereotype.Repository;
import ru.moseichuck.dto.OrderEntity;
import ru.moseichuck.exception.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private static final String COLUMNS = "id, customer_name, amount";

    private final DataSource dataSource;

    public JdbcOrderRepository(DataSource dataSource) {
        this.dataSource = new TransactionAwareDataSourceProxy(dataSource);
    }

    @Override
    public int save(OrderEntity order) {
        String sql = "INSERT INTO orders (customer_name, amount) VALUES (?, ?)";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, order.getCustomerName());
            statement.setDouble(2, order.getAmount());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new RepositoryException("База данных не вернула идентификатор созданного заказа");
                }
                return generatedKeys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить заказ", e);
        }
    }

    @Override
    public Optional<OrderEntity> findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM orders WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return findSingle(statement);
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти заказ по id " + id, e);
        }
    }

    @Override
    public Optional<OrderEntity> findByCustomerName(String customerName) {
        String sql = "SELECT " + COLUMNS + " FROM orders WHERE customer_name = ? ORDER BY id LIMIT 1";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customerName);
            return findSingle(statement);
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти заказ покупателя " + customerName, e);
        }
    }

    @Override
    public List<OrderEntity> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM orders ORDER BY id";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            List<OrderEntity> orders = new ArrayList<>();
            while (resultSet.next()) {
                orders.add(map(resultSet));
            }
            return orders;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось получить список заказов", e);
        }
    }

    @Override
    public boolean update(OrderEntity order) {
        if (order.getId() == null) {
            throw new IllegalArgumentException("Для обновления заказа требуется идентификатор");
        }
        String sql = "UPDATE orders SET customer_name = ?, amount = ? WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, order.getCustomerName());
            statement.setDouble(2, order.getAmount());
            statement.setInt(3, order.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось обновить заказ с id " + order.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось удалить заказ с id " + id, e);
        }
    }

    private Optional<OrderEntity> findSingle(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return Optional.of(map(resultSet));
            }
            return Optional.empty();
        }
    }

    private OrderEntity map(ResultSet resultSet) throws SQLException {
        return new OrderEntity(
                resultSet.getInt("id"),
                resultSet.getString("customer_name"),
                resultSet.getDouble("amount")
        );
    }
}
