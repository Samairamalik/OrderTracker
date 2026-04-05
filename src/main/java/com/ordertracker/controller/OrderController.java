package com.ordertracker.controller;

import com.ordertracker.model.Order;
import com.ordertracker.model.Pair;
import com.ordertracker.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ── Pages ─────────────────────────────────────────────────────────────────

    @GetMapping("/")
    public String dashboard(Model model) {
        Pair<Integer, Double> stats = orderService.getStats();
        model.addAttribute("totalOrders",  stats.getFirst());
        model.addAttribute("totalRevenue", String.format("%.2f", stats.getSecond()));
        model.addAttribute("statusCounts", orderService.getStatusCounts());
        model.addAttribute("recentOrders", orderService.getAllOrders());
        return "index";
    }

    @GetMapping("/place-order")
    public String placeOrderForm() {
        return "place-order";
    }

    @PostMapping("/place-order")
    public String placeOrder(@RequestParam String customerName,
                             @RequestParam String customerEmail,
                             @RequestParam String itemName,
                             @RequestParam(defaultValue = "0") int quantity,
                             @RequestParam(defaultValue = "0") double price,
                             Model model) {
        if (customerName.isBlank() || itemName.isBlank() || quantity <= 0 || price <= 0) {
            model.addAttribute("error", "INVALID INPUT — All fields are required.");
            return "place-order";
        }
        Order order = orderService.placeOrder(customerName, customerEmail,
                                              itemName, quantity, price);
        model.addAttribute("order",   order);
        model.addAttribute("success", true);
        return "place-order";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders";
    }

    @GetMapping("/track")
    public String trackForm() {
        return "track";
    }

    @GetMapping("/track/{orderId}")
    public String trackOrder(@PathVariable String orderId, Model model) {
        Order order = orderService.getOrder(orderId.toUpperCase());
        if (order != null) {
            model.addAttribute("order", order);
        } else {
            model.addAttribute("trackError", "ORDER NOT FOUND // ID: " + orderId);
        }
        return "track";
    }

    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable String orderId) {
        orderService.cancelOrder(orderId);
        return "redirect:/track/" + orderId;
    }

    // ── REST API ──────────────────────────────────────────────────────────────

    @GetMapping("/api/order/{orderId}")
    @ResponseBody
    public Map<String, Object> getOrderStatus(@PathVariable String orderId) {
        Order order = orderService.getOrder(orderId.toUpperCase());
        Map<String, Object> resp = new HashMap<>();
        if (order != null) {
            resp.put("orderId",     order.getOrderId());
            resp.put("status",      order.getStatus().name());
            resp.put("displayName", order.getStatus().getDisplayName());
            resp.put("hexColor",    order.getStatus().getHexColor());
            resp.put("step",        order.getStatus().getStep());
        } else {
            resp.put("error", "NOT_FOUND");
        }
        return resp;
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats() {
        Pair<Integer, Double> stats = orderService.getStats();
        Map<String, Object> resp = new HashMap<>(orderService.getStatusCounts());
        resp.put("totalOrders",  stats.getFirst());
        resp.put("totalRevenue", stats.getSecond());
        return resp;
    }
}
