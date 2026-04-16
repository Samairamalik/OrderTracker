package com.ordertracker.service;

import java.util.List;

import com.ordertracker.model.Order;

public final class StatsUtil {

    private StatsUtil() {
    }

    // Week 7: Generic method with bounded type.
    public static <T extends Number> double average(List<T> values) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (T value : values) {
            sum += value.doubleValue();
        }
        return sum / values.size();
    }

    public static PairStats summarize(List<Order> orders) {
        double revenue = 0.0;
        int delivered = 0;
        for (Order order : orders) {
            revenue += order.getTotalPrice();
            if ("DELIVERED".equals(order.getStatus().name())) {
                delivered++;
            }
        }
        return new PairStats(revenue, delivered);
    }

    public record PairStats(double revenue, int deliveredCount) {
    }
}
