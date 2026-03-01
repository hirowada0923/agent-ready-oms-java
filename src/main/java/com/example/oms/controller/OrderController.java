package com.example.oms.controller;

import com.example.oms.entity.Order;
import com.example.oms.service.MasterService;
import com.example.oms.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final MasterService masterService;

    public OrderController(OrderService orderService, MasterService masterService) {
        this.orderService = orderService;
        this.masterService = masterService;
    }

    @GetMapping("/orders")
    public String ordersPage(
            @RequestParam(value = "status", defaultValue = "すべて") String status,
            Model model) {
        model.addAttribute("orders", orderService.getOrders(status));
        model.addAttribute("products", masterService.getProducts());
        model.addAttribute("customers", masterService.getCustomers());
        model.addAttribute("currentStatus", status);
        model.addAttribute("statusList", java.util.List.of("すべて", "未対応", "準備中", "出荷済", "完了"));
        return "orders";
    }

    @PostMapping("/orders/create")
    public String createOrder(
            @RequestParam("customer_id") Long customerId,
            @RequestParam("product_ids") List<Long> productIds,
            @RequestParam("quantities") List<Integer> quantities,
            RedirectAttributes redirectAttributes) {
        List<Map<String, Integer>> itemsData = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            if (quantities.get(i) > 0) {
                Map<String, Integer> item = new HashMap<>();
                item.put("productId", productIds.get(i).intValue());
                item.put("quantity", quantities.get(i));
                itemsData.add(item);
            }
        }

        try {
            orderService.createOrder(customerId, itemsData);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/orders/{orderId}/status")
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam("status") String status) {
        orderService.updateStatus(orderId, status);
        return "redirect:/orders";
    }
}
