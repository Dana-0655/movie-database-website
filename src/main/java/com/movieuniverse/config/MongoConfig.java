package com.movieuniverse.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.movieuniverse.repository")
public class MongoConfig {
    // MongoDB connection is configured via application.properties
    // Spring Data MongoDB auto-configures connection to MongoDB Atlas
}

