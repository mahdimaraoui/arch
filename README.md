# UniShop — Évaluation 2 : refactoring et API REST

Application **UniShop** évoluée à partir du point de départ du TP1 (Servlets/JSP + JDBC direct),
avec une démarche de refactoring et une API REST.

## Architecture

L’application est une application Spring Boot (WAR exécutable) :
- **modèle** : objets métier purs (`Produit`, `Client`, `Commande`, `LigneCommande`, `StatutCommande`, `TotalCommande`)
- **DTO** : records de requête/réponse avec validation Bean Validation
- **repository** : l’unique accès SQL (JdbcTemplate) vers `produit`, `client`, `commande`, `lignecommande`
- **service** : logique métier, orchestration sans règles embarquées (calcul, paiement, facture, notification, journal)
- **controller REST** : `/api/produits`, `/api/clients`, `/api/commandes` (Springdoc/Swagger UI)
- **web** : les anciens servlets sont remplacés par des contrôleurs MVC qui rendent les JSP existantes
- **erreur** : `GlobalExceptionHandler` + `ErrorResponse` (format JSON unique, sans détail technique)

Schéma de packages :

```
tn.unishop
├── UniShopApplication
├── config/      OpenApiConfig
├── controller/  ProduitController, ClientController, CommandeController
├── dto/         DTO records (validation)
├── exception/   ResourceNotFoundException, BusinessException,
│                StockInsuffisantException, RequeteInvalideException,
│                ErrorResponse, GlobalExceptionHandler
├── mapper/      ProduitMapper, ClientMapper, CommandeMapper
├── model/       Produit, Client, Commande, LigneCommande, StatutCommande
├── repository/  ProduitRepository, ClientRepository, CommandeRepository
└── service/     ProduitService, ClientService, CommandeService,
                 CalculateurPrix, TotalCommande, ModePaiement (+ PaiementCB,
                 PaiementPayPal, PaiementVirement), FactureService,
                 NotificationService, JournalService
```

## Refactoring (mouvements appliques)

| Avant (TP1) | Après (Évaluation 2) |
|---|---|
| `ProduitDAO.lister()`, `ProduitDAO.rechercher()`, `ProduitDAO.trouverParId()` | `ProduitRepository` (JdbcTemplate, requêtes préparées) |
| Règles transactionnelles dans `CommandeDAO.enregistrer()` | Orchestrateur `CommandeService` (avec `@Transactional`) ; règles de quantité/stock déplacées dans le service ; le DAO ne fait que persister |
| `CommandeServlet.doPost()` gérait nom/e-mail/quantité/produitId et appelait le DAO | `PageController` (MVC) valide le formulaire ; `CommandeService.createPourNouveauClient()` crée le client et la commande dans la même transaction ; le mode de paiement (`CB`, `PAYPAL`, `VIREMENT`) est appliqué via l’interface `ModePaiement` |
| Montant calculé inline (`prix * quantite`) | `CalculateurPrix` : `calculerMontantLigne` (Extract Method) + `calculerTotal` (Extract Class `TotalCommande`) |
| Pas de séparation facture/notification/journal | `FactureService`, `NotificationService`, `JournalService` sont des classes dédiées |
| Servlets dupliqués pour catalogue, recherche, détail, commande | `PageController` rend les mêmes JSP (URLs conservées : `/produits`, `/recherche?q=`, `/produit?id=`, `/commande?id=`) |
| Connexion JDBC manuelle (db.properties) | Spring Boot datasource ; identifiants fournis par variables d’environnement |

Modifications du schéma / des règles métier non transposées (schéma existant non modifiable sans droits DDL) :
- le paiement est simulé et journalisé (pas de colonne `mode_paiement` dans la table `commande`) ;
- pas de contrainte d’unicité sur `email` (la base existante contient deux lignes avec le même email) ;
- le prix reste `prix unitaire x quantité`, sans remise ni TVA (règle UniShop du point de départ).

## API REST

Base : `http://127.0.0.1:8083` (port configuré dans `src/main/resources/application.properties`).

Endpoints :

- Produits : `GET /api/produits` (filtre `?categorie=`, `?q=`), `GET /api/produits/{id}`, `POST /api/produits`, `PUT /api/produits/{id}`, `DELETE /api/produits/{id}`
- Clients : `GET /api/clients`, `GET /api/clients/{id}`, `POST /api/clients`, `PUT /api/clients/{id}`, `DELETE /api/clients/{id}` (409 si des commandes le référencent)
- Commandes : `GET /api/commandes`, `GET /api/commandes/{id}`, `POST /api/commandes` (clientId + modePaiement CB/PAYPAL/VIREMENT + lignes avec produitId/quantite), `PATCH /api/commandes/{id}/statut`

Swagger UI : `http://127.0.0.1:8083/swagger-ui.html`
Contrat OpenAPI : `http://127.0.0.1:8083/v3/api-docs`

Codes HTTP principaux : `400` validation, `404` ressource introuvable, `409` règle métier (ex. suppression interdite), `422` stock insuffisant, `500` erreur interne non détaillée.

## Base de données

La base `unishop_db` existe déjà (script `database/unishop_db.sql`). La table est créée avec des noms en minuscules (`produit`, `client`, `commande`, `lignecommande`). Les identifiants ne sont pas stockés : lancer avec

```powershell
$env:DB_PASSWORD = "<mot de passe du compte unishop_user>"
java -jar target\UniShop.war
```

(`DB_USER` peut être redéfini pour changer l’utilisateur, la valeur par défaut est `unishop_user`.)
Sans mot de passe, l’application ne démarre pas avec une erreur d’accès à la base (aucun identifiant n’est codé en dur).

## Build et tests

```powershell
mvn clean test package
```

Le WAR exécutable produit est `target\UniShop.war`. Les tests unitaires couvrent le calcul des prix (`CalculateurPrixTest`).
