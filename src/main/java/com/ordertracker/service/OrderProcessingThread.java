package com.ordertracker.service;

import java.util.function.Consumer;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;

import javafx.application.Platform;

public class OrderProcessingThread extends Thread {

    // Slower, easier-to-observe progression timings (in ms)
    private static final long VALIDATING_DELAY_MS = 5000;
    private static final long PAYMENT_DELAY_MS = 7000;
    private static final long CONFIRMED_DELAY_MS = 8000;
    private static final long SHIPPING_DELAY_MS = 10000;
    private static final long DELIVERED_DELAY_MS = 12000;

    private final Order order;
    private final Consumer<OrderStatus> statusListener;

    public OrderProcessingThread(Order order) {
        this(order, null);
    }

    public OrderProcessingThread(Order order, Consumer<OrderStatus> statusListener) {
        this.order = order;
        this.statusListener = statusListener;
        this.setName("OrderProcessor-" + order.getOrderId());
    }

    @Override
    public void run() {
        try {
            updateStatus(OrderStatus.VALIDATING, VALIDATING_DELAY_MS);
            Thread.yield();
            updateStatus(OrderStatus.PAYMENT_PROCESSING, PAYMENT_DELAY_MS);
            updateStatus(OrderStatus.CONFIRMED, CONFIRMED_DELAY_MS);
            updateStatus(OrderStatus.SHIPPING, SHIPPING_DELAY_MS);
            updateStatus(OrderStatus.DELIVERED, DELIVERED_DELAY_MS);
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
                if (statusListener != null) {
                    statusListener.accept(status);
                }
            }
        });
    }
}
