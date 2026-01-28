package com.greenleaf.backend.repository;

import com.greenleaf.backend.model.Plant;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.math.BigDecimal;

@Repository
public interface PlantRepository extends MongoRepository<Plant, String> {
    
    List<Plant> findByCategory(String category);
    
    List<Plant> findByNameContainingIgnoreCase(String name);
    
    @Query("{'price': {$lte: ?0}}")
    List<Plant> findByPriceLessThanEqual(BigDecimal maxPrice);
    
    List<Plant> findByCareLevel(String careLevel);
    
    List<Plant> findByTagsIn(List<String> tags);
    
    List<Plant> findByStockQuantityGreaterThan(Integer quantity);
}