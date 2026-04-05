package com.ordertracker.service;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderStatus;
import com.ordertracker.model.Pair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

// Week 8: Collection Framework  |  Week 7: Generic Pair
@Service
public class OrderService {

    // Week 8: ArrayList + HashMap
    private final ArrayList<Order>        orders   = new ArrayList<>();
    private final HashMap<String, Order>  orderMap = new HashMap<>();

    public Order placeOrder(String customerName, String customerEmail,
                            String itemName, int quantity, double price) {
        Order order = new Order(customerName, customerEmail, itemName, quantity, price);
        orders.add(order);
        orderMap.put(order.getOrderId(), order);

        // Week 3: start background thread
        OrderProcessingThread t = new OrderProcessingThread(order);
        t.setDaemon(true);
        t.start();
        return order;
    }

    public Order getOrder(String orderId) {
        return orderMap.get(orderId);
    }

    public List<Order> getAllOrders() {
        ArrayList<Order> copy = new ArrayList<>(orders);
        Collections.reverse(copy);
        return copy;
    }

    // Week 8: Iterator usage
    public List<Order> getOrdersByStatus(OrderStatus status) {
        List<Order> filtered = new ArrayList<>();
        Iterator<Order> it = orders.iterator();
        while (it.hasNext()) {
            Order o = it.next();
            if (o.getStatus() == status) filtered.add(o);
        }
        return filtered;
    }

    // Week 7: Generic Pair<totalCount, totalRevenue>
    public Pair<Integer, Double> getStats() {
        int    count   = orders.size();          // Week 2: autoboxing when stored
        double revenue = 0.0;
        for (Order o : orders) {
            revenue += o.getTotalPrice();
        }
        return new Pair<>(count, revenue);
    }

    public Map<String, Object> getStatusCounts() {
        Map<String, Object> counts = new HashMap<>();
        for (OrderStatus s : OrderStatus.values()) {
            long c = 0;
            for (Order o : orders) if (o.getStatus() == s) c++;
            counts.put(s.name(), c);
        }
        long active = 0;
        for (Order o : orders) {
            if (o.getStatus() != OrderStatus.DELIVERED
             && o.getStatus() != OrderStatus.CANCELLED) active++;
        }
        counts.put("active", active);
        return counts;
    }

    public boolean cancelOrder(String orderId) {
        Order o = orderMap.get(orderId);
        if (o != null && o.getStatus() != OrderStatus.DELIVERED) {
            o.setStatus(OrderStatus.CANCELLED);
            return true;
        }
        return false;
    }
}
