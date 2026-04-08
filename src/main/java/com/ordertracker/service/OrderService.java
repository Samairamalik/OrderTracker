package com.ordertracker.service;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrderService {

    private final ObservableList<Order> orders = FXCollections.observableArrayList();

    public Order placeOrder(String customerName, String customerEmail,
                            String itemName, int quantity, double price) {
        Order order = new Order(customerName, customerEmail, itemName, quantity, price);
        orders.add(order);

        OrderProcessingThread t = new OrderProcessingThread(order);
        t.setDaemon(true);
        t.start();
        return order;
    }

    public ObservableList<Order> getOrders() {
        return orders;
    }

    public boolean cancelOrder(String orderId) {
        for (Order o : orders) {
            if (o.getOrderId().equals(orderId)) {
                if (o.getStatus() != OrderStatus.DELIVERED) {
                    o.setStatus(OrderStatus.CANCELLED);
                    return true;
                }
            }
        }
        return false;
    }
}
