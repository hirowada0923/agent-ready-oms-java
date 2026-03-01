package com.example.oms.service;

import com.example.oms.entity.Customer;
import com.example.oms.entity.Product;
import com.example.oms.repository.CustomerRepository;
import com.example.oms.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MasterService {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public MasterService(ProductRepository productRepository, CustomerRepository customerRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    // ── Product ──

    @Transactional(readOnly = true)
    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public Product createProduct(String name, int price, int stock) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setStockQuantity(stock);
        return productRepository.save(product);
    }

    public Product updateProductStock(Long productId, int newStock) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStockQuantity(newStock);
            return productRepository.save(product);
        }
        return null;
    }

    public void deleteProduct(Long productId) {
        productRepository.deleteById(productId);
    }

    // ── Customer ──

    @Transactional(readOnly = true)
    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public Customer createCustomer(String name, String address, String contact, String nameKana) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setAddress(address);
        customer.setContact(contact);
        customer.setNameKana(nameKana);
        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long customerId) {
        customerRepository.deleteById(customerId);
    }
}
