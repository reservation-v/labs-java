package ru.moseichuck.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.moseichuck.dto.OrderEntity;
import ru.moseichuck.exception.OrderNotFoundException;
import ru.moseichuck.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultOrderServiceTest {

    @Mock
    private OrderRepository repository;

    @InjectMocks
    private DefaultOrderService service;

    @Test
    void savePassesOrderFieldsAndReturnsGeneratedId() {
        when(repository.save(any(OrderEntity.class))).thenReturn(17);

        assertEquals(17, service.save("Анна", 42.5));

        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(repository).save(captor.capture());
        OrderEntity order = captor.getValue();
        assertNull(order.getId());
        assertEquals("Анна", order.getCustomerName());
        assertEquals(42.5, order.getAmount());
    }

    @Test
    void findByIdReturnsOrder() {
        OrderEntity order = new OrderEntity(17, "Анна", 42.5);
        when(repository.findById(17)).thenReturn(Optional.of(order));

        assertEquals(order, service.findById(17));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(17)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.findById(17));
    }

    @Test
    void findByCustomerNameReturnsOrder() {
        OrderEntity order = new OrderEntity(17, "Анна", 42.5);
        when(repository.findByCustomerName("Анна")).thenReturn(Optional.of(order));

        assertEquals(order, service.findByCustomerName("Анна"));
    }

    @Test
    void findByCustomerNameThrowsWhenMissing() {
        when(repository.findByCustomerName("Анна")).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.findByCustomerName("Анна"));
    }

    @Test
    void findAllReturnsOrders() {
        List<OrderEntity> orders = List.of(new OrderEntity(17, "Анна", 42.5));
        when(repository.findAll()).thenReturn(orders);

        assertEquals(orders, service.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenNoOrdersExist() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void updateSavesChangesById() {
        OrderEntity order = new OrderEntity(17, "Ирина", 85);
        when(repository.update(order)).thenReturn(true);

        service.update(order);

        verify(repository).update(order);
    }

    @Test
    void updateThrowsWhenOrderIsMissing() {
        OrderEntity order = new OrderEntity(17, "Ирина", 85);
        when(repository.update(order)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> service.update(order));
    }

    @Test
    void updateRequiresId() {
        OrderEntity order = new OrderEntity("Ирина", 85);

        assertThrows(IllegalArgumentException.class, () -> service.update(order));
    }

    @Test
    void deleteRemovesOrderById() {
        when(repository.deleteById(17)).thenReturn(true);

        service.deleteById(17);

        verify(repository).deleteById(17);
    }

    @Test
    void deleteThrowsWhenOrderIsMissing() {
        when(repository.deleteById(17)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> service.deleteById(17));
    }
}
