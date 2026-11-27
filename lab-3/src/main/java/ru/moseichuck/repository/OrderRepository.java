package ru.moseichuck.repository;

import ru.moseichuck.dto.OrderEntity;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    int save(OrderEntity order);

    Optional<OrderEntity> findById(int id);

    Optional<OrderEntity> findByCustomerName(String customerName);

    List<OrderEntity> findAll();

    boolean update(OrderEntity order);

    boolean deleteById(int id);
}
