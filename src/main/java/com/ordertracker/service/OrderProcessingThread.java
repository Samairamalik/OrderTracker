package com.ordertracker.service;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;
import javafx.application.Platform;

public class OrderProcessingThread extends Thread {

    private final Order order;

    public OrderProcessingThread(Order order) {
        this.order = order;
        this.setName("OrderProcessor-" + order.getOrderId());
    }

    @Override
    public void run() {
        try {
            updateStatus(OrderStatus.VALIDATING, 1500);
            updateStatus(OrderStatus.PAYMENT_PROCESSING, 2000);
            updateStatus(OrderStatus.CONFIRMED, 2500);
            updateStatus(OrderStatus.SHIPPING, 3000);
            updateStatus(OrderStatus.DELIVERED, 4000);
        } catch (InterruptedException e) {
            Platform.runLater(() -> order.setStatus(OrderStatus.CANCELLED));
            Thread.currentThread().interrupt();
        }
    }

    private void updateStatus(OrderStatus status, long delay) throws InterruptedException {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InterruptedException();
        }
        if (delay > 0) {
            Thread.sleep(delay);
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InterruptedException();
        }
        Platform.runLater(() -> {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                order.setStatus(status);
            }
        });
    }
}
