package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "carts")
public class Cart {
    
    @Id
    private String id;
    
    private String userId; // Reference to user
    
    private List<CartItem> items = new ArrayList<>();
    
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructor for new cart
    public Cart(String userId) {
        this.userId = userId;
        this.items = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Calculate total amount
    public void calculateTotal() {
        this.totalAmount = items.stream()
                .map(CartItem::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Add item to cart
    public void addItem(CartItem newItem) {
        // Check if item already exists
        boolean itemExists = false;
        for (CartItem item : items) {
            if (item.getPlantId().equals(newItem.getPlantId())) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                itemExists = true;
                break;
            }
        }
        
        if (!itemExists) {
            items.add(newItem);
        }
        
        calculateTotal();
        updatedAt = LocalDateTime.now();
    }
    
    // Remove one quantity of item
    public boolean removeOneQuantity(String plantId) {
        for (CartItem item : items) {
            if (item.getPlantId().equals(plantId)) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                    calculateTotal();
                    updatedAt = LocalDateTime.now();
                    return true;
                } else {
                    // Remove completely if quantity is 1
                    return removeItem(plantId);
                }
            }
        }
        return false;
    }
    
    // Remove item completely
    public boolean removeItem(String plantId) {
        boolean removed = items.removeIf(item -> item.getPlantId().equals(plantId));
        if (removed) {
            calculateTotal();
            updatedAt = LocalDateTime.now();
        }
        return removed;
    }
    
    // Update item quantity
    public boolean updateQuantity(String plantId, Integer quantity) {
        if (quantity <= 0) {
            return removeItem(plantId);
        }
        
        for (CartItem item : items) {
            if (item.getPlantId().equals(plantId)) {
                item.setQuantity(quantity);
                calculateTotal();
                updatedAt = LocalDateTime.now();
                return true;
            }
        }
        return false;
    }
    
    // Clear cart
    public void clear() {
        items.clear();
        totalAmount = BigDecimal.ZERO;
        updatedAt = LocalDateTime.now();
    }
    
    // Get total items count
    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
