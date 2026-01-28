package com.greenleaf.backend.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@Slf4j
public class DatabaseConfig {
    
    @Autowired
    private MongoTemplate mongoTemplate;
    
    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            try {
                // Get database name
                String dbName = mongoTemplate.getDb().getName();
                log.info("✅ Connected to MongoDB database: {}", dbName);
                
                // List all collections (for debugging)
                mongoTemplate.getDb().listCollectionNames().forEach(collection -> {
                    log.info("📁 Collection: {}", collection);
                });
                
                log.info("🌿 GreenLeaf Spring Backend database initialized successfully!");
                
            } catch (Exception e) {
                log.error("❌ Error connecting to MongoDB: {}", e.getMessage());
                throw e;
            }
        };
    }
}