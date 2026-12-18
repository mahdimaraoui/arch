# UniShop SOA / BPMN 2.0 — Évaluation 3

Moteur BPMN **Flowable 7.2.0** embarqué dans une application Spring Boot 3.5 / Java 21, tournant sur le port **8085**. Il orchestre en temps réel l'API REST UniShop (Évaluation 2, port 8083) via des service tasks BPMN.

## Architecture

- **Moteur BPMN (Flowable)** — port 8085, expose son propre REST API et déploie automatiquement `src/main/resources/processes/commande.bpmn20.xml`.
- **API REST UniShop** — port 8083 (Évaluation 2, déjà livrée), consommée par les service tasks.
- **Orchestration** : `CreerClient` → `CreerCommande` → `PayerCommande` → `NotifierClient`.

## Processus BPMN (`processusCommandeUniShop`)

1. `start` — événement de démarrage (variables : clientNom, clientEmail, modePaiement, produitId, quantite, statut).
2. `creerClient` — service task : `POST /api/clients` sur UniShop → stocke `clientId`.
3. `creerCommande` — service task : `POST /api/commandes` sur UniShop → stocke `commandeId`.
4. `payerCommande` — service task : `PATCH /api/commandes/{id}/statut` sur UniShop.
5. `notifierClient` — service task : notification (trace console).
6. `fin` — événement de fin.

## Lancement

```bash
# 1. Verifier qu'UniShop (Eval 2) est lance sur le port 8083
#    (java -jar target/UniShop.war avec DB_PASSWORD defini)

# 2. Lancer le moteur BPMN (Eval 3) sur le port 8085
set UNISHOP_URL=http://127.0.0.1:8083
java -jar target/unishop-soa-bpmn-1.0.0.jar
```

## Endpoints du moteur BPMN (port 8085)

- `GET  /api/processus/sante` — santé
- `POST /api/processus/demarrer` — démarre une instance (corps JSON avec les variables)
- `GET  /api/processus/instances` — liste les instances en cours

Exemple de démarrage :

```bash
curl -X POST http://127.0.0.1:8085/api/processus/demarrer ^
  -H "Content-Type: application/json" ^
  -d "{\"clientNom\":\"Mahdi Maraoui\",\"clientEmail\":\"mahdi@example.com\",\"modePaiement\":\"PAYPAL\",\"produitId\":1,\"quantite\":2,\"statut\":\"LIVREE\"}"
```

## Build

```bash
mvn clean package
```

## Preuves

Les captures et transcript de l'orchestration réelle sont dans `_evidence/`.
