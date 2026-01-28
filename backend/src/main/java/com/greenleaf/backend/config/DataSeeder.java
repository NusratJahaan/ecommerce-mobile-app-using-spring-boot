package com.greenleaf.backend.config;

import com.greenleaf.backend.model.Plant;
import com.greenleaf.backend.repository.PlantRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.Arrays;

@Configuration
@Slf4j
public class DataSeeder {
    
    @Autowired
    private PlantRepository plantRepository;
    
    @Bean
    @Profile("!test") // Don't run in tests
    public CommandLineRunner seedData() {
        return args -> {
            // Check if plants already exist
            if (plantRepository.count() == 0) {
                log.info("🌱 Seeding sample plants data...");
                
                // Sample plants data
                Plant[] samplePlants = {
                    new Plant(
                        "Monstera Deliciosa",
                        "Also known as the Swiss Cheese Plant, this tropical beauty features large, glossy leaves with natural holes.",
                        new BigDecimal("39.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1520412099551-62b6bafeb5bb?w=400",
                        25
                    ),
                    new Plant(
                        "Snake Plant",
                        "A hardy, low-maintenance plant that's perfect for beginners. Excellent air purifier.",
                        new BigDecimal("24.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1593482892290-5d188b9e56dc?w-400",
                        50
                    ),
                    new Plant(
                        "Peace Lily",
                        "Beautiful white flowers and glossy leaves. Thrives in low light conditions.",
                        new BigDecimal("29.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1485955900006-10f4d324d411?w=400",
                        30
                    ),
                    new Plant(
                        "Fiddle Leaf Fig",
                        "Trendy plant with large, violin-shaped leaves. Makes a statement in any room.",
                        new BigDecimal("49.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?w=400",
                        15
                    ),
                    new Plant(
                        "Aloe Vera",
                        "Medicinal plant with soothing gel inside its leaves. Easy to care for.",
                        new BigDecimal("19.99"),
                        "Succulent",
                        "https://images.unsplash.com/photo-1523362628745-0c100150b504?w=400",
                        40
                    ),
                    new Plant(
                        "Spider Plant",
                        "Produces baby spiderettes that can be propagated. Very adaptable and pet-friendly.",
                        new BigDecimal("17.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1545243421-89e5c9b6d12c?w=400",
                        35
                    ),
                    new Plant(
                        "Pothos Golden",
                        "Fast-growing vine with heart-shaped leaves. Perfect for hanging baskets.",
                        new BigDecimal("14.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1517191434949-5e90cd67d2b6?w=400",
                        60
                    ),
                    new Plant(
                        "ZZ Plant",
                        "Extremely drought-tolerant with glossy, dark green leaves. Virtually indestructible.",
                        new BigDecimal("34.99"),
                        "Indoor",
                        "https://images.unsplash.com/photo-1566728281243-6917a8d1478c?w=400",
                        20
                    )
                };
                
                // Set additional properties
                for (Plant plant : samplePlants) {
                    plant.setRating(4.5 + (Math.random() * 0.5)); // 4.5-5.0 rating
                    plant.setReviewCount((int)(Math.random() * 100) + 20); // 20-120 reviews
                    
                    // Set tags based on category
                    if (plant.getCategory().equals("Indoor")) {
                        plant.setTags(Arrays.asList("low-light", "easy-care", "air-purifying"));
                        plant.setCareLevel("Easy");
                        plant.setSunlight("Low to Medium");
                        plant.setWatering("Low");
                    } else if (plant.getCategory().equals("Succulent")) {
                        plant.setTags(Arrays.asList("drought-tolerant", "sun-loving", "pet-friendly"));
                        plant.setCareLevel("Very Easy");
                        plant.setSunlight("Bright");
                        plant.setWatering("Very Low");
                    }
                }
                
                // Save all plants
                plantRepository.saveAll(Arrays.asList(samplePlants));
                
                log.info("✅ Successfully seeded {} plants", samplePlants.length);
            } else {
                log.info("📊 Database already has {} plants", plantRepository.count());
            }
        };
    }
}