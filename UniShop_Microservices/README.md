# UniShop Microservices — Évaluation 4

Architecture microservices adaptée de UniShop (Évaluation 2), décomposée en trois services autonomes
plus une passerelle Spring Cloud Gateway, inspirée du TP Microservices ShopSmart.

## Services

| Service | Rôle | Port | Base MySQL |
|---------|------|------|------------|
| produit-service | Catalogue produits + réservation de stock | 8086 | unishop_produit |
| commande-service | Commandes (consomme produit-service) | 8087 | unishop_commande |
| gateway-service | Spring Cloud Gateway (RoutesConfig) | 8084 | — |

## Principes respectés

- **Une base par service** : `unishop_produit` et `unishop_commande`, chacun avec son propre compte
  MySQL limité à SA base. Refus inter-bases (erreur MySQL 1142) prouvé dans les deux sens.
- **Services exposés et consommés** : commande-service consomme produit-service via
  `RestClient` + `@Value("${produit.url}")` + `SimpleClientHttpRequestFactory`.
- **Traduction des erreurs** : 409 (stock insuffisant), 404 (introuvable), 503 (catalogue indisponible)
  via `GlobalExceptionHandler` + `ErreurResponse`.
- **Passerelle** : `RoutesConfig` avec BOM Spring Cloud 2025.0.0, port 8084.

## Lancement

Terminal 1 — produit-service (8086) :
```
set DB_PRODUIT_PASSWORD=<mdp>
java -jar produit-service/target/produit-service-1.0.0.jar
```

Terminal 2 — commande-service (8087) :
```
set DB_COMMANDE_PASSWORD=<mdp>
set PRODUIT_URL=http://127.0.0.1:8086
java -jar commande-service/target/commande-service-1.0.0.jar
```

Terminal 3 — gateway-service (8084) :
```
java -jar gateway-service/target/gateway-service-1.0.0.jar
```

## Preuves

Les captures et transcript sont dans `_evidence/` (refus 1142, traduction 409/404/503,
appels via passerelle, réservation de stock).
