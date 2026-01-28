package com.greenleaf.backend.controller;

import com.greenleaf.backend.dto.PlantDTO;
import com.greenleaf.backend.dto.PlantRequest;
import com.greenleaf.backend.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/plants")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PlantController {
    
    @Autowired
    private PlantService plantService;
    
    // Get all plants (public)
    @GetMapping
    public ResponseEntity<List<PlantDTO>> getAllPlants() {
        List<PlantDTO> plants = plantService.getAllPlants();
        return ResponseEntity.ok(plants);
    }
    
    // Get plant by ID (public)
    @GetMapping("/{id}")
    public ResponseEntity<PlantDTO> getPlantById(@PathVariable String id) {
        return plantService.getPlantById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Create plant (admin only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlantDTO> createPlant(@Valid @RequestBody PlantRequest plantRequest) {
        PlantDTO createdPlant = plantService.createPlant(plantRequest);
        return ResponseEntity.ok(createdPlant);
    }
    
    // Update plant (admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlantDTO> updatePlant(
            @PathVariable String id,
            @Valid @RequestBody PlantRequest plantRequest) {
        
        return plantService.updatePlant(id, plantRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Delete plant (admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePlant(@PathVariable String id) {
        boolean deleted = plantService.deletePlant(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // Search plants (public)
    @GetMapping("/search")
    public ResponseEntity<List<PlantDTO>> searchPlants(@RequestParam String query) {
        List<PlantDTO> plants = plantService.searchPlants(query);
        return ResponseEntity.ok(plants);
    }
    
    // Get plants by category (public)
    @GetMapping("/category/{category}")
    public ResponseEntity<List<PlantDTO>> getPlantsByCategory(@PathVariable String category) {
        List<PlantDTO> plants = plantService.getPlantsByCategory(category);
        return ResponseEntity.ok(plants);
    }
    
    // Get plants in stock (public)
    @GetMapping("/in-stock")
    public ResponseEntity<List<PlantDTO>> getPlantsInStock() {
        List<PlantDTO> plants = plantService.getPlantsInStock();
        return ResponseEntity.ok(plants);
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Plant service is running");
    }
}