package com.movieuniverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MovieUniverse Backend Application
 * Spring Boot application entry point for the Movie Universe API
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        // Load .env file
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        // Set system properties for Spring Boot to pick up
        if (dotenv.get("MONGODB_URI") != null) {
            System.setProperty("spring.data.mongodb.uri", dotenv.get("MONGODB_URI"));
        }
        if (dotenv.get("DB_NAME") != null) {
            System.setProperty("spring.data.mongodb.database", dotenv.get("DB_NAME"));
        }
        if (dotenv.get("PORT") != null) {
            System.setProperty("server.port", dotenv.get("PORT"));
        }
        if (dotenv.get("VOYAGE_API_KEY") != null) {
            System.setProperty("VOYAGE_API_KEY", dotenv.get("VOYAGE_API_KEY"));
        }

        SpringApplication.run(BackendApplication.class, args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(false);
            }

            @Override
            public void addViewControllers(ViewControllerRegistry registry) {
                // Forward root / to /index.html
                // Spring Boot auto-serves classpath:/static/ — no custom handler needed
                registry.addViewController("/").setViewName("forward:/index.html");
            }
        };
    }
}
