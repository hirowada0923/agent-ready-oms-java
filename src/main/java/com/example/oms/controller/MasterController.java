package com.example.oms.controller;

import com.example.oms.service.MasterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/master")
public class MasterController {

    private final MasterService masterService;

    public MasterController(MasterService masterService) {
        this.masterService = masterService;
    }

    // ── Products ──

    @GetMapping("/products")
    public String productsPage(Model model) {
        model.addAttribute("products", masterService.getProducts());
        return "products";
    }

    @PostMapping("/products/create")
    public String createProduct(
            @RequestParam("name") String name,
            @RequestParam("price") int price,
            @RequestParam("stock") int stock) {
        masterService.createProduct(name, price, stock);
        return "redirect:/master/products";
    }

    @PostMapping("/products/{productId}/stock")
    public String updateProductStock(
            @PathVariable Long productId,
            @RequestParam("stock") int stock) {
        masterService.updateProductStock(productId, stock);
        return "redirect:/master/products";
    }

    // ── Customers ──

    @GetMapping("/customers")
    public String customersPage(Model model) {
        model.addAttribute("customers", masterService.getCustomers());
        return "customers";
    }

    @PostMapping("/customers/create")
    public String createCustomer(
            @RequestParam("name") String name,
            @RequestParam(value = "name_kana", required = false) String nameKana,
            @RequestParam("address") String address,
            @RequestParam(value = "contact", required = false) String contact) {
        masterService.createCustomer(name, address, contact, nameKana);
        return "redirect:/master/customers";
    }

    @PostMapping("/customers/{customerId}/delete")
    public String deleteCustomer(@PathVariable Long customerId) {
        masterService.deleteCustomer(customerId);
        return "redirect:/master/customers";
    }
}
