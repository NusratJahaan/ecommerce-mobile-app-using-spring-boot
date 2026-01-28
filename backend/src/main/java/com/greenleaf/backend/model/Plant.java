package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.TextIndexed;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "plants")
public class Plant {
    
    @Id
    private String id;
    
    @TextIndexed
    private String name;
    
    private String description;
    
    private BigDecimal price;
    
    private String category; // Indoor, Outdoor, Succulent, Flowering, etc.
    
    private String imageUrl;
    
    private Integer stockQuantity;
    
    private Double rating;
    
    private Integer reviewCount;
    
    private List<String> tags; // ["easy-care", "low-light", "pet-friendly"]
    
    private String careLevel; // Easy, Moderate, Difficult
    
    private String sunlight; // Low, Medium, Bright
    
    private String watering; // Low, Moderate, High
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructor for creating new plants
    public Plant(String name, String description, BigDecimal price, String category, 
                 String imageUrl, Integer stockQuantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.stockQuantity = stockQuantity;
        this.rating = 0.0;
        this.reviewCount = 0;
        this.tags = List.of();
        this.careLevel = "Moderate";
        this.sunlight = "Medium";
        this.watering = "Moderate";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}