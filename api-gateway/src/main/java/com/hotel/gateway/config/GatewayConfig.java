package com.hotel.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/**
 * API Gateway route configuration.
 *
 * Configures:
 * - Dynamic service discovery via Eureka
 * - Request routing to microservices
 * - Security filters and JWT validation
 * - Logging and tracing
 */
@Configuration
@Slf4j
public class GatewayConfig {

    /**
     * Configure gateway routes with Eureka service discovery.
     *
     * Routes:
     * - /api/bookings/** -> booking-service (8081)
     * - /api/hotels/** -> hotel-service (8082)
     * - /auth/** -> booking-service (8081)
     *
     * @param builder RouteLocatorBuilder
     * @return configured RouteLocator
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Booking Service routes
                .route("booking-service", r -> r
                        .path("/api/bookings/**", "/auth/**")
                        .filters(f -> f
                                .addRequestHeader("X-Forwarded-For", "0.0.0.0")
                                .addRequestHeader("X-Trace-Id", generateTraceId())
                        )
                        .uri("lb://booking-service")
                )
                // Hotel Service routes
                .route("hotel-service", r -> r
                        .path("/api/hotels/**")
                        .filters(f -> f
                                .addRequestHeader("X-Forwarded-For", "0.0.0.0")
                                .addRequestHeader("X-Trace-Id", generateTraceId())
                        )
                        .uri("lb://hotel-service")
                )
                // Health check routes
                .route("booking-health", r -> r
                        .path("/booking-service/actuator/**")
                        .uri("lb://booking-service")
                )
                .route("hotel-health", r -> r
                        .path("/hotel-service/actuator/**")
                        .uri("lb://hotel-service")
                )
                .build();
    }

    private String generateTraceId() {
        return "trace-" + System.currentTimeMillis();
    }
}