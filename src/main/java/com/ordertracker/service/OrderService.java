package com.ordertracker.service;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.ordertracker.model.Order;
import com.ordertracker.model.OrderSnapshot;
import com.ordertracker.model.OrderStatus;
import com.ordertracker.model.Pair;

import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrderService {

        private final ObservableList<Order> orders = FXCollections.observableArrayList(
            order -> new Observable[]{
                order.statusProperty(),
                order.quantityProperty(),
                order.priceProperty(),
                order.discountPercentProperty()
            }
        );
    private final ObservableList<String> auditMessages = FXCollections.observableArrayList();

    private final List<String> eventQueue = new ArrayList<>();
    private final Map<String, Thread> activeWorkers = new HashMap<>();

    private final Object inventoryLock = new Object();
    private final Object billingLock = new Object();
    private volatile boolean auditConsumerStarted;
    private int syncDemoCounter;

    public enum ProcessingMode {
        THREAD_CLASS,
        RUNNABLE
    }

    public synchronized void startAuditConsumer() {
        if (auditConsumerStarted) {
            return;
        }
        Thread logConsumer = new Thread(this::consumeEventsLoop, "Audit-Consumer");
        logConsumer.setDaemon(true);
        logConsumer.start();
        auditConsumerStarted = true;
    }

    public Order placeOrder(String customerName, String customerEmail,
                            String itemName, int quantity, double price) {
        return placeOrder(customerName, customerEmail, itemName, quantity, price, 0, 0.0, ProcessingMode.THREAD_CLASS);
    }

    public Order placeOrder(String customerName, String customerEmail,
                            String itemName, int quantity, double price,
                            Integer loyaltyPoints, Double discountPercent,
                            ProcessingMode mode) {
        Order order = new Order(customerName, customerEmail, itemName, quantity, price, loyaltyPoints, discountPercent);
        orders.add(order);
        publishEvent("Placed order " + order.getOrderId() + " for " + order.getCustomerName());

        Thread worker;
        if (mode == ProcessingMode.RUNNABLE) {
            worker = new Thread(
                    new OrderProcessingRunnable(order, status -> publishEvent(statusMessage(order, status))),
                    "OrderRunnable-" + order.getOrderId()
            );
        } else {
            worker = new OrderProcessingThread(order, status -> publishEvent(statusMessage(order, status)));
        }

        worker.setDaemon(true);
        activeWorkers.put(order.getOrderId(), worker);
        worker.start();
        return order;
    }

    public ObservableList<Order> getOrders() {
        return orders;
    }

    public ObservableList<String> getAuditMessages() {
        return auditMessages;
    }

    public boolean cancelOrder(String orderId) {
        for (Order o : orders) {
            if (o.getOrderId().equals(orderId)) {
                if (o.getStatus() != OrderStatus.DELIVERED) {
                    o.setStatus(OrderStatus.CANCELLED);
                    publishEvent("Cancelled order " + o.getOrderId());
                    return true;
                }
            }
        }
        return false;
    }

    // Week 4: synchronized method.
    public synchronized void publishEvent(String message) {
        eventQueue.add(message);
        notifyAll();
    }

    // Week 4: wait()/notify() based inter-thread communication.
    public synchronized String waitForNextEvent() throws InterruptedException {
        while (eventQueue.isEmpty()) {
            wait();
        }
        return eventQueue.remove(0);
    }

    public Thread.State getWorkerState(String orderId) {
        Thread worker = activeWorkers.get(orderId);
        return worker == null ? null : worker.getState();
    }

    // Week 3: join() usage.
    public boolean waitForCompletion(String orderId, long timeoutMs) throws InterruptedException {
        Thread worker = activeWorkers.get(orderId);
        if (worker == null) {
            return false;
        }
        worker.join(timeoutMs);
        return !worker.isAlive();
    }

    public Pair<Integer, Double> getKpiSummary() {
        int count = orders.size();
        double revenue = 0.0;
        for (Order order : orders) {
            revenue += order.getTotalPrice();
        }
        return new Pair<>(count, revenue);
    }

    // Week 4: synchronization block + deadlock prevention by fixed lock ordering.
    public String runSyncDemo() {
        synchronized (inventoryLock) {
            syncDemoCounter++;
        }
        synchronized (billingLock) {
            syncDemoCounter++;
        }
        return "Synchronized blocks executed in deterministic order (deadlock-safe). Counter=" + syncDemoCounter;
    }

    public void saveAsTextFile(Path filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath.toFile(), StandardCharsets.UTF_8)) {
            writer.write("orderId,customerName,customerEmail,itemName,quantity,price,status,timestamp,loyaltyPoints,discountPercent\n");

            // Week 8: Iterator over List/Collection.
            Iterator<Order> iterator = orders.iterator();
            while (iterator.hasNext()) {
                writer.write(iterator.next().toCsvRow());
                writer.write("\n");
            }
        }
        publishEvent("Saved text snapshot to " + filePath);
    }

    public int loadFromTextFile(Path filePath) throws IOException {
        int loaded = 0;
        try (FileReader fileReader = new FileReader(filePath.toFile(), StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(fileReader)) {

            String line = reader.readLine();
            if (line == null) {
                return 0;
            }
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    orders.add(Order.fromCsvRow(line));
                    loaded++;
                }
            }
        }
        publishEvent("Loaded " + loaded + " orders from text file");
        return loaded;
    }

    public void backupToBinary(Path filePath) throws IOException {
        List<OrderSnapshot> snapshots = new ArrayList<>();
        for (Order order : orders) {
            snapshots.add(order.toSnapshot());
        }
        try (FileOutputStream fos = new FileOutputStream(filePath.toFile());
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(snapshots);
        }
        publishEvent("Binary backup created at " + filePath);
    }

    @SuppressWarnings("unchecked")
    public int restoreFromBinary(Path filePath) throws IOException, ClassNotFoundException {
        List<OrderSnapshot> snapshots;
        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            snapshots = (List<OrderSnapshot>) ois.readObject();
        }
        orders.clear();
        for (OrderSnapshot snapshot : snapshots) {
            orders.add(new Order(snapshot));
        }
        publishEvent("Restored " + snapshots.size() + " orders from binary backup");
        return snapshots.size();
    }

    public String findOrderLineById(Path filePath, String orderId) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(filePath.toFile(), "r")) {
            String line;
            while ((line = raf.readLine()) != null) {
                if (line.startsWith(orderId + ",")) {
                    return new String(line.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
                }
            }
            return null;
        }
    }

    public double getAverageOrderValue() {
        List<Double> values = new ArrayList<>();
        for (Order order : orders) {
            // Week 2: Autoboxing primitive double into Double wrapper.
            values.add(order.getTotalPrice());
        }
        return StatsUtil.average(values);
    }

    private void consumeEventsLoop() {
        while (true) {
            try {
                String event = waitForNextEvent();
                Platform.runLater(() -> auditMessages.add("[" + java.time.LocalTime.now().withNano(0) + "] " + event));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private String statusMessage(Order order, OrderStatus status) {
        return order.getOrderId() + " -> " + status.getDisplayName();
    }
}
