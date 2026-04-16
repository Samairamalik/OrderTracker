package com.ordertracker.model;

import java.io.Serial;
import java.io.Serializable;

// Week 6: Used for serialization/deserialization backup.
public class OrderSnapshot implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String orderId;
    private final String customerName;
    private final String customerEmail;
    private final String itemName;
    private final int quantity;
    private final double price;
    private final OrderStatus status;
    private final String timestamp;
    private final Integer loyaltyPoints;
    private final Double discountPercent;

    public OrderSnapshot(String orderId, String customerName, String customerEmail,
                         String itemName, int quantity, double price,
                         OrderStatus status, String timestamp,
                         Integer loyaltyPoints, Double discountPercent) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
        this.timestamp = timestamp;
        this.loyaltyPoints = loyaltyPoints;
        this.discountPercent = discountPercent;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public Double getDiscountPercent() {
        return discountPercent;
    }
}
