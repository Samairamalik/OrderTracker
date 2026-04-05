package com.ordertracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

// Week 1: Encapsulation  |  Week 6: Serializable
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String orderId;
    private final String customerName;
    private final String customerEmail;
    private final String itemName;
    private final int    quantity;   // Week 2: stored as primitive, exposed via wrapper getter
    private final double price;
    private OrderStatus  status;
    private final String timestamp;

    public Order(String customerName, String customerEmail,
                 String itemName, int quantity, double price) {
        this.orderId       = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerName  = customerName;
        this.customerEmail = customerEmail;
        this.itemName      = itemName;
        this.quantity      = quantity;
        this.price         = price;
        this.status        = OrderStatus.PENDING;
        this.timestamp     = LocalDateTime.now()
                               .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String      getOrderId()       { return orderId; }
    public String      getCustomerName()  { return customerName; }
    public String      getCustomerEmail() { return customerEmail; }
    public String      getItemName()      { return itemName; }
    public Integer     getQuantity()      { return quantity; }   // Week 2: autoboxing
    public Double      getPrice()         { return price; }      // Week 2: autoboxing
    public OrderStatus getStatus()        { return status; }
    public String      getTimestamp()     { return timestamp; }

    public synchronized void setStatus(OrderStatus status) {
        if (status != null) this.status = status;
    }

    // Used in templates as order.totalPrice
    public double getTotalPrice() {
        return price * quantity;
    }
}
