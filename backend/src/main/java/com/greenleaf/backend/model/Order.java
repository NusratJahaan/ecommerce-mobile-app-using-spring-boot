package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {
    
    @Id
    private String id;
    
    private String orderNumber; // Unique order number like "GL-20240127-001"
    
    private String userId;
    
    private List<OrderItem> items = new ArrayList<>();
    
    private ShippingInfo shippingInfo;
    
    private String paymentMethod; // "cod", "card", "bkash", "nagad"
    
    private String paymentStatus; // "pending", "paid", "failed"
    
    private String orderStatus; // "pending", "processing", "shipped", "delivered", "cancelled"
    
    private BigDecimal subtotal;
    
    private BigDecimal shippingFee = new BigDecimal("5.00");
    
    private BigDecimal totalAmount;
    
    private String notes;
    
    private LocalDateTime orderDate;
    
    private LocalDateTime updatedAt;
    
    private LocalDateTime estimatedDeliveryDate;
    
    // Constructor for creating new order
    public Order(String userId, List<OrderItem> items, ShippingInfo shippingInfo, 
                 String paymentMethod, String notes) {
        this.userId = userId;
        this.items = items;
        this.shippingInfo = shippingInfo;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.paymentStatus = "pending";
        this.orderStatus = "pending";
        this.orderDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.estimatedDeliveryDate = LocalDateTime.now().plusDays(3); // 3 days from now
        
        calculateTotals();
        generateOrderNumber();
    }
    
    // Calculate subtotal and total
    private void calculateTotals() {
        this.subtotal = items.stream()
                .map(OrderItem::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        this.totalAmount = this.subtotal.add(this.shippingFee);
    }
    
    // Generate unique order number
    private void generateOrderNumber() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int)(Math.random() * 1000));
        this.orderNumber = "GL-" + timestamp.substring(timestamp.length() - 8) + "-" + random;
    }
    
    // Update order status
    public void updateStatus(String newStatus) {
        this.orderStatus = newStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Update payment status
    public void updatePaymentStatus(String newPaymentStatus) {
        this.paymentStatus = newPaymentStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Get total items count
    public int getTotalItems() {
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }
}