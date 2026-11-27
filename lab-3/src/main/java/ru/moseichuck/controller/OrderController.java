package ru.moseichuck.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import ru.moseichuck.dto.OrderEntity;
import ru.moseichuck.dto.OrderRequest;
import ru.moseichuck.exception.OrderNotFoundException;
import ru.moseichuck.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public int save(@Valid @RequestBody OrderRequest request) {
        return service.save(request.customerName(), request.amount());
    }

    @GetMapping("/{id}")
    public OrderEntity findById(@PathVariable("id") int id) {
        return service.findById(id);
    }

    @GetMapping(params = "customerName")
    public OrderEntity findByCustomerName(@RequestParam("customerName") String customerName) {
        return service.findByCustomerName(customerName);
    }

    @GetMapping
    public List<OrderEntity> findAll() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id") int id, @Valid @RequestBody OrderRequest request) {
        service.update(new OrderEntity(id, request.customerName(), request.amount()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") int id) {
        service.deleteById(id);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
