package com.ordertracker.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Order extends PricedEntity {
    private final StringProperty orderId;
    private final StringProperty customerName;
    private final StringProperty customerEmail;
    private final StringProperty itemName;
    private final IntegerProperty quantity;
    private final DoubleProperty price;
    private final ObjectProperty<OrderStatus> status;
    private final StringProperty timestamp;
    private final ObjectProperty<Integer> loyaltyPoints;
    private final ObjectProperty<Double> discountPercent;

    public Order(String customerName, String customerEmail,
                 String itemName, int quantity, double price) {
        this(customerName, customerEmail, itemName, quantity, price, 0, 0.0);
    }

    // Week 1: constructor overloading.
    public Order(String customerName, String customerEmail,
                 String itemName, int quantity, double price,
                 Integer loyaltyPoints, Double discountPercent) {
        this("USD", customerName, customerEmail, itemName, quantity, price, loyaltyPoints, discountPercent);
    }

    public Order(String currency, String customerName, String customerEmail,
                 String itemName, int quantity, double price,
                 Integer loyaltyPoints, Double discountPercent) {
        super(currency);
        this.orderId = new SimpleStringProperty(generateOrderId());
        this.customerName = new SimpleStringProperty(customerName);
        this.customerEmail = new SimpleStringProperty(customerEmail);
        this.itemName = new SimpleStringProperty(itemName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
        this.status = new SimpleObjectProperty<>(OrderStatus.PENDING);
        this.timestamp = new SimpleStringProperty(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        this.loyaltyPoints = new SimpleObjectProperty<>(loyaltyPoints == null ? 0 : loyaltyPoints);
        this.discountPercent = new SimpleObjectProperty<>(discountPercent == null ? 0.0 : discountPercent);
    }

    public Order(OrderSnapshot snapshot) {
        super();
        this.orderId = new SimpleStringProperty(snapshot.getOrderId());
        this.customerName = new SimpleStringProperty(snapshot.getCustomerName());
        this.customerEmail = new SimpleStringProperty(snapshot.getCustomerEmail());
        this.itemName = new SimpleStringProperty(snapshot.getItemName());
        this.quantity = new SimpleIntegerProperty(snapshot.getQuantity());
        this.price = new SimpleDoubleProperty(snapshot.getPrice());
        this.status = new SimpleObjectProperty<>(snapshot.getStatus());
        this.timestamp = new SimpleStringProperty(snapshot.getTimestamp());
        this.loyaltyPoints = new SimpleObjectProperty<>(snapshot.getLoyaltyPoints());
        this.discountPercent = new SimpleObjectProperty<>(snapshot.getDiscountPercent());
    }

    private String generateOrderId() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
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

    public Integer getLoyaltyPoints() {
        return loyaltyPoints.get();
    }

    public ObjectProperty<Integer> loyaltyPointsProperty() {
        return loyaltyPoints;
    }

    public Double getDiscountPercent() {
        return discountPercent.get();
    }

    public ObjectProperty<Double> discountPercentProperty() {
        return discountPercent;
    }

    public void setDiscountPercent(Double discountPercent) {
        this.discountPercent.set(discountPercent == null ? 0.0 : discountPercent);
    }

    @Override
    public double getSubtotal() {
        return getPrice() * getQuantity();
    }

    // Week 1: method overloading.
    public double getTotalPrice(double extraDiscountPercent) {
        return applyDiscount(extraDiscountPercent);
    }

    public double getTotalPrice() {
        return applyDiscount();
    }

    public double applyDiscount() {
        return applyDiscount(getDiscountPercent());
    }

    public double applyDiscount(double percent) {
        double safeDiscount = Math.max(0.0, Math.min(100.0, percent));
        return getSubtotal() * (1 - safeDiscount / 100.0);
    }

    public OrderSnapshot toSnapshot() {
        return new OrderSnapshot(
                getOrderId(),
                getCustomerName(),
                getCustomerEmail(),
                getItemName(),
                getQuantity(),
                getPrice(),
                getStatus(),
                getTimestamp(),
                getLoyaltyPoints(),
                getDiscountPercent()
        );
    }

    public String toCsvRow() {
        return String.join(",",
                getOrderId(),
                getCustomerName(),
                getCustomerEmail(),
                getItemName(),
                String.valueOf(getQuantity()),
                String.valueOf(getPrice()),
                getStatus().name(),
                getTimestamp(),
                String.valueOf(getLoyaltyPoints()),
                String.valueOf(getDiscountPercent())
        );
    }

    public static Order fromCsvRow(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 10) {
            throw new IllegalArgumentException("Invalid CSV row for Order");
        }
        Order order = new Order(
                parts[1],
                parts[2],
                parts[3],
                Integer.parseInt(parts[4]),
                Double.parseDouble(parts[5]),
                Integer.valueOf(parts[8]),
                Double.valueOf(parts[9])
        );
        order.orderId.set(parts[0]);
        order.status.set(OrderStatus.valueOf(parts[6]));
        order.timestamp.set(parts[7]);
        return order;
    }
}
