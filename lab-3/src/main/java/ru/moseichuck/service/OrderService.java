package ru.moseichuck.service;

import ru.moseichuck.dto.OrderEntity;

import java.util.List;

public interface OrderService {

    int save(String customerName, double amount);

    OrderEntity findById(int id);

    OrderEntity findByCustomerName(String customerName);

    List<OrderEntity> findAll();

    void update(OrderEntity order);

    void deleteById(int id);
}
