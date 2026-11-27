package ru.moseichuck.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(int id) {
        super("Заказ с id " + id + " не найден");
    }

    public OrderNotFoundException(String customerName) {
        super("Заказ покупателя " + customerName + " не найден");
    }
}
