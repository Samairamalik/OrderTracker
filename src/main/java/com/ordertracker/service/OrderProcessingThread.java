package com.ordertracker.service;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;

// Week 3: Thread creation using Thread class
// Week 4: Thread synchronization via synchronized setStatus()
public class OrderProcessingThread extends Thread {

    private final Order order;

    public OrderProcessingThread(Order order) {
        this.order = order;
        this.setName("OrderProcessor-" + order.getOrderId());
    }

    // Week 3: Overriding run() method
    @Override
    public void run() {
        try {
            // Simulate full order processing pipeline
            // Each stage uses Thread.sleep() — Week 3

            Thread.sleep(1500);
            order.setStatus(OrderStatus.VALIDATING);

            Thread.sleep(2000);
            order.setStatus(OrderStatus.PAYMENT_PROCESSING);

            Thread.sleep(2500);
            order.setStatus(OrderStatus.CONFIRMED);

            Thread.sleep(3000);
            order.setStatus(OrderStatus.SHIPPING);

            Thread.sleep(4000);
            order.setStatus(OrderStatus.DELIVERED);

        } catch (InterruptedException e) {
            // If interrupted, cancel the order
            order.setStatus(OrderStatus.CANCELLED);
            Thread.currentThread().interrupt();
        }
    }
}
