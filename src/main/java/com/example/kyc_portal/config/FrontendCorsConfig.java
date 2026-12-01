package com.example.kyc_portal.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Allows the Angular frontend to call this backend from another address (CORS).
 * The allowed addresses come from app.cors.allowed-origins in application.properties
 * (on Render: the APP_CORS_ORIGINS environment variable). Patterns like
 * https://*.vercel.app are allowed.
 */
@Configuration
public class FrontendCorsConfig {

    private final String[] allowedOrigins;

    public FrontendCorsConfig(@Value("${app.cors.allowed-origins:http://localhost:4200}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {

        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry.addMapping("/**")
                        .allowedOriginPatterns(allowedOrigins)
                        .allowedMethods("*")
                        .allowedHeaders("*");

            }

        };

    }

}
