package com.greenleaf.backend.service;

import com.greenleaf.backend.dto.PlantDTO;
import com.greenleaf.backend.dto.PlantRequest;
import com.greenleaf.backend.model.Plant;
import com.greenleaf.backend.repository.PlantRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PlantService {
    
    @Autowired
    private PlantRepository plantRepository;
    
    // Convert Plant entity to DTO
    private PlantDTO convertToDTO(Plant plant) {
        return PlantDTO.builder()
                .id(plant.getId())
                .name(plant.getName())
                .description(plant.getDescription())
                .price(plant.getPrice())
                .category(plant.getCategory())
                .imageUrl(plant.getImageUrl())
                .stockQuantity(plant.getStockQuantity())
                .rating(plant.getRating())
                .reviewCount(plant.getReviewCount())
                .tags(plant.getTags())
                .careLevel(plant.getCareLevel())
                .sunlight(plant.getSunlight())
                .watering(plant.getWatering())
                .build();
    }
    
    // Get all plants
    public List<PlantDTO> getAllPlants() {
        List<Plant> plants = plantRepository.findAll();
        log.info("Retrieved {} plants from database", plants.size());
        return plants.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Get plant by ID
    public Optional<PlantDTO> getPlantById(String id) {
        return plantRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    // Create new plant
    public PlantDTO createPlant(PlantRequest plantRequest) {
        Plant plant = new Plant(
                plantRequest.getName(),
                plantRequest.getDescription(),
                plantRequest.getPrice(),
                plantRequest.getCategory(),
                plantRequest.getImageUrl(),
                plantRequest.getStockQuantity()
        );
        
        if (plantRequest.getTags() != null) {
            plant.setTags(plantRequest.getTags());
        }
        
        if (plantRequest.getCareLevel() != null) {
            plant.setCareLevel(plantRequest.getCareLevel());
        }
        
        if (plantRequest.getSunlight() != null) {
            plant.setSunlight(plantRequest.getSunlight());
        }
        
        if (plantRequest.getWatering() != null) {
            plant.setWatering(plantRequest.getWatering());
        }
        
        Plant savedPlant = plantRepository.save(plant);
        
        // Log creation asynchronously
        logPlantCreationAsync(savedPlant);
        
        return convertToDTO(savedPlant);
    }
    
    // Update plant
    public Optional<PlantDTO> updatePlant(String id, PlantRequest plantRequest) {
        return plantRepository.findById(id)
                .map(plant -> {
                    plant.setName(plantRequest.getName());
                    plant.setDescription(plantRequest.getDescription());
                    plant.setPrice(plantRequest.getPrice());
                    plant.setCategory(plantRequest.getCategory());
                    plant.setImageUrl(plantRequest.getImageUrl());
                    plant.setStockQuantity(plantRequest.getStockQuantity());
                    plant.setTags(plantRequest.getTags());
                    plant.setCareLevel(plantRequest.getCareLevel());
                    plant.setSunlight(plantRequest.getSunlight());
                    plant.setWatering(plantRequest.getWatering());
                    plant.setUpdatedAt(java.time.LocalDateTime.now());
                    
                    Plant updatedPlant = plantRepository.save(plant);
                    return convertToDTO(updatedPlant);
                });
    }
    
    // Delete plant
    public boolean deletePlant(String id) {
        if (plantRepository.existsById(id)) {
            plantRepository.deleteById(id);
            log.info("Deleted plant with ID: {}", id);
            return true;
        }
        return false;
    }
    
    // Search plants by name
    public List<PlantDTO> searchPlants(String query) {
        List<Plant> plants = plantRepository.findByNameContainingIgnoreCase(query);
        return plants.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Get plants by category
    public List<PlantDTO> getPlantsByCategory(String category) {
        List<Plant> plants = plantRepository.findByCategory(category);
        return plants.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Get plants in stock
    public List<PlantDTO> getPlantsInStock() {
        List<Plant> plants = plantRepository.findByStockQuantityGreaterThan(0);
        return plants.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Async method to log plant creation
    @Async
    public CompletableFuture<Void> logPlantCreationAsync(Plant plant) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("🌱 New plant created: ID={}, Name={}, Price=${}, Stock={}", 
                        plant.getId(), plant.getName(), plant.getPrice(), plant.getStockQuantity());
            } catch (Exception e) {
                log.error("Error logging plant creation", e);
            }
        });
    }
    
    // Update plant stock (used when items are purchased)
    @Async
    public CompletableFuture<Boolean> updateStockAsync(String plantId, Integer quantityChange) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Optional<Plant> plantOpt = plantRepository.findById(plantId);
                if (plantOpt.isPresent()) {
                    Plant plant = plantOpt.get();
                    int newStock = plant.getStockQuantity() - quantityChange;
                    if (newStock >= 0) {
                        plant.setStockQuantity(newStock);
                        plant.setUpdatedAt(java.time.LocalDateTime.now());
                        plantRepository.save(plant);
                        log.info("Updated stock for plant {}: {} -> {}", 
                                plant.getName(), plant.getStockQuantity() + quantityChange, newStock);
                        return true;
                    }
                }
                return false;
            } catch (Exception e) {
                log.error("Error updating stock for plant ID: {}", plantId, e);
                return false;
            }
        });
    }
}
