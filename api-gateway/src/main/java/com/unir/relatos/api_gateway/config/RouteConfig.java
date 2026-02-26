package com.unir.relatos.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("ms-books-catalogue", r -> r.path("/ms-books-catalogue/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://ms-books-catalogue"))
                .route("ms-books-payments", r -> r.path("/ms-books-payments/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://ms-books-payments"))
                .route("ms-books-search", r -> r.path("/ms-books-search/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://ms-books-search"))
                .build();
    }
}
