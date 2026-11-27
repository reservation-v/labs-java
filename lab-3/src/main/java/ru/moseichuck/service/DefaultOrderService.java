package ru.moseichuck.service;

import org.springframework.stereotype.Service;
import ru.moseichuck.dto.OrderEntity;
import ru.moseichuck.exception.OrderNotFoundException;
import ru.moseichuck.repository.OrderRepository;

import java.util.List;

@Service
public class DefaultOrderService implements OrderService {

    private final OrderRepository repository;

    public DefaultOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String customerName, double amount) {
        return repository.save(new OrderEntity(customerName, amount));
    }

    @Override
    public OrderEntity findById(int id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public OrderEntity findByCustomerName(String customerName) {
        return repository.findByCustomerName(customerName)
                .orElseThrow(() -> new OrderNotFoundException(customerName));
    }

    @Override
    public List<OrderEntity> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(OrderEntity order) {
        if (order.getId() == null) {
            throw new IllegalArgumentException("Для обновления заказа требуется идентификатор");
        }
        if (!repository.update(order)) {
            throw new OrderNotFoundException(order.getId());
        }
    }

    @Override
    public void deleteById(int id) {
        if (!repository.deleteById(id)) {
            throw new OrderNotFoundException(id);
        }
    }
}
