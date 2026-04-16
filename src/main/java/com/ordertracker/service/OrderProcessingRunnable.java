package com.ordertracker.service;

import java.util.function.Consumer;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;

import javafx.application.Platform;

// Week 3: Thread creation using Runnable.
public class OrderProcessingRunnable implements Runnable {

    private static final long VALIDATING_DELAY_MS = 1400;
    private static final long PAYMENT_DELAY_MS = 1400;
    private static final long CONFIRMED_DELAY_MS = 1400;
    private static final long SHIPPING_DELAY_MS = 1400;
    private static final long DELIVERED_DELAY_MS = 1400;

    private final Order order;
    private final Consumer<OrderStatus> statusListener;

    public OrderProcessingRunnable(Order order, Consumer<OrderStatus> statusListener) {
        this.order = order;
        this.statusListener = statusListener;
    }

    @Override
    public void run() {
        try {
            advance(OrderStatus.VALIDATING, VALIDATING_DELAY_MS);
            Thread.yield();
            advance(OrderStatus.PAYMENT_PROCESSING, PAYMENT_DELAY_MS);
            advance(OrderStatus.CONFIRMED, CONFIRMED_DELAY_MS);
            advance(OrderStatus.SHIPPING, SHIPPING_DELAY_MS);
            advance(OrderStatus.DELIVERED, DELIVERED_DELAY_MS);
        } catch (InterruptedException ex) {
            Platform.runLater(() -> order.setStatus(OrderStatus.CANCELLED));
            Thread.currentThread().interrupt();
        }
    }

    private void advance(OrderStatus status, long delay) throws InterruptedException {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InterruptedException();
        }
        Thread.sleep(delay);
        Platform.runLater(() -> {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                order.setStatus(status);
                if (statusListener != null) {
                    statusListener.accept(status);
                }
            }
        });
    }
}
