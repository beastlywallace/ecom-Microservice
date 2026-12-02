package com.ecommerce.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("product-service-exact", r -> r
                        .path("/api/products")
                        .filters(f-> f.retry(retryConfig -> retryConfig
                                .setRetries(10)
                                .setMethods(HttpMethod.GET)))
//                        .filters(f-> f.circuitBreaker(config->config
//                                .setName("ecomBreaker")
//                                .setFallbackUri("forward:/fallback/products")))
                        .uri("lb://PRODUCT-SERVICE"))
                .route("product-service", r -> r
                        .path("/api/products/**")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/products")))
                        .uri("lb://PRODUCT-SERVICE"))
                .route("user-service-exact", r -> r
                        .path("/api/users")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/users")))
                        .uri("lb://USER-SERVICE"))
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/users")))
                        .uri("lb://USER-SERVICE"))
                .route("order-service-exact", r -> r
                        .path("/api/orders")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/order")))
                        .uri("lb://ORDER-SERVICE"))
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/order")))
                        .uri("lb://ORDER-SERVICE"))
                .route("cart-service-exact", r -> r
                        .path("/api/cart")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/order")))
                        .uri("lb://ORDER-SERVICE"))
                .route("cart-service", r -> r
                        .path("/api/cart/**")
                        .filters(f-> f.circuitBreaker(config->config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/order")))
                        .uri("lb://ORDER-SERVICE"))
                .route("eureka-server", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.setPath("/"))
                        .uri("http://localhost:8761"))
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761"))
                .build();
    }
}