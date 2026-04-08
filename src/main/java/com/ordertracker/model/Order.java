package com.ordertracker.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Order {
    private final StringProperty orderId;
    private final StringProperty customerName;
    private final StringProperty customerEmail;
    private final StringProperty itemName;
    private final IntegerProperty quantity;
    private final DoubleProperty price;
    private final ObjectProperty<OrderStatus> status;
    private final StringProperty timestamp;

    public Order(String customerName, String customerEmail,
                 String itemName, int quantity, double price) {
        this.orderId = new SimpleStringProperty("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        this.customerName = new SimpleStringProperty(customerName);
        this.customerEmail = new SimpleStringProperty(customerEmail);
        this.itemName = new SimpleStringProperty(itemName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
        this.status = new SimpleObjectProperty<>(OrderStatus.PENDING);
        this.timestamp = new SimpleStringProperty(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    public String getOrderId() { return orderId.get(); }
    public StringProperty orderIdProperty() { return orderId; }

    public String getCustomerName() { return customerName.get(); }
    public StringProperty customerNameProperty() { return customerName; }

    public String getCustomerEmail() { return customerEmail.get(); }
    public StringProperty customerEmailProperty() { return customerEmail; }

    public String getItemName() { return itemName.get(); }
    public StringProperty itemNameProperty() { return itemName; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public OrderStatus getStatus() { return status.get(); }
    public ObjectProperty<OrderStatus> statusProperty() { return status; }
    
    public void setStatus(OrderStatus newStatus) {
        if (newStatus != null) {
            this.status.set(newStatus);
        }
    }

    public String getTimestamp() { return timestamp.get(); }
    public StringProperty timestampProperty() { return timestamp; }

    public double getTotalPrice() {
        return getPrice() * getQuantity();
    }
}
