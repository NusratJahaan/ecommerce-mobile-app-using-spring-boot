package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    private String plantId;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    
    // Calculate total for this order item
    public BigDecimal getItemTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}