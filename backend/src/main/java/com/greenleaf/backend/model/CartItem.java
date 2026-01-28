package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Transient;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    
    private String plantId;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    
    @Transient // This won't be stored in MongoDB, will be fetched when needed
    private Plant plantDetails;
    
    // Constructor without plantDetails
    public CartItem(String plantId, String name, BigDecimal price, Integer quantity, String imageUrl) {
        this.plantId = plantId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }
    
    // Calculate total for this item
    public BigDecimal getItemTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}