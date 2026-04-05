package com.ordertracker.model;

// Week 2: Enum with constructor and methods
public enum OrderStatus {

    PENDING("Awaiting Processing", "#555555", 0),
    VALIDATING("Validating Order", "#C8A951", 1),
    PAYMENT_PROCESSING("Processing Payment", "#C8A951", 2),
    CONFIRMED("Order Confirmed", "#7AB648", 3),
    SHIPPING("Out for Delivery", "#4A9EBF", 4),
    DELIVERED("Delivered", "#7AB648", 5),
    CANCELLED("Cancelled", "#BF4A4A", -1);

    private final String displayName;
    private final String hexColor;
    private final int step;

    // Enum constructor
    OrderStatus(String displayName, String hexColor, int step) {
        this.displayName = displayName;
        this.hexColor = hexColor;
        this.step = step;
    }

    public String getDisplayName() { return displayName; }
    public String getHexColor()    { return hexColor; }
    public int    getStep()        { return step; }
}
