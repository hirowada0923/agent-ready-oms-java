package com.example.oms.service;

import com.example.oms.entity.Order;
import com.example.oms.entity.OrderItem;
import com.example.oms.entity.Product;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /**
     * 受注を作成する。
     * items_data: List of Maps like {"productId": 1, "quantity": 2}
     */
    public Order createOrder(Long customerId, List<Map<String, Integer>> itemsData) {
        int totalAmount = 0;

        // 受注データの作成
        Order order = new Order();
        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderNumber(orderNumber);

        // customer_id を直接セットするために Customer エンティティを参照
        com.example.oms.entity.Customer customer = new com.example.oms.entity.Customer();
        customer.setId(customerId);
        order.setCustomer(customer);
        order.setStatus("未対応");

        // 在庫チェックと合計金額の計算
        for (Map<String, Integer> item : itemsData) {
            Long productId = item.get("productId").longValue();
            int quantity = item.get("quantity");

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product ID " + productId + " not found."));

            if (product.getStockQuantity() < quantity) {
                throw new RuntimeException(
                        "Insufficient stock for " + product.getName() +
                                " (Available: " + product.getStockQuantity() + ")");
            }

            // 在庫を減らす
            product.setStockQuantity(product.getStockQuantity() - quantity);
            productRepository.save(product);

            totalAmount += product.getPrice() * quantity;

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(product.getPrice());
            order.addItem(orderItem);
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrders(String status) {
        if (status == null || status.isEmpty() || "ALL".equals(status) || "すべて".equals(status)) {
            return orderRepository.findAllByOrderByCreatedAtDesc();
        }
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public Order updateStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(newStatus);
            return orderRepository.save(order);
        }
        return null;
    }
}
