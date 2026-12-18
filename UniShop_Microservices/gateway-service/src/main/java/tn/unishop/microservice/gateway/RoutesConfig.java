package tn.unishop.microservice.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration des routes de la passerelle (port 8084).
 *  /api/produits/**   -> produit-service (http://127.0.0.1:8086)
 *  /api/commandes/**  -> commande-service (http://127.0.0.1:8087)
 */
@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("produit-service", r -> r.path("/api/produits/**")
                        .uri("http://127.0.0.1:8086"))
                .route("commande-service", r -> r.path("/api/commandes/**")
                        .uri("http://127.0.0.1:8087"))
                .build();
    }
}
