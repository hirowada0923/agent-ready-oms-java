package com.example.oms.controller;

import com.example.oms.entity.Order;
import com.example.oms.entity.Product;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public DashboardController(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        long totalOrders = orderRepository.count();
        long totalProducts = productRepository.count();
        int totalSales = orderRepository.findAll().stream()
                .mapToInt(Order::getTotalAmount)
                .sum();

        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalSales", totalSales);

        return "dashboard";
    }
}
