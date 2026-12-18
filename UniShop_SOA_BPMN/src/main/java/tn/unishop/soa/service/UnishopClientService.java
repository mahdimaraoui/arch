package tn.unishop.soa.service;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Qualifier;
import tn.unishop.soa.model.ClientRequest;
import tn.unishop.soa.model.ClientResponse;
import tn.unishop.soa.model.CommandeRequest;
import tn.unishop.soa.model.CommandeResponse;
import tn.unishop.soa.model.LigneRequest;
import tn.unishop.soa.model.StatutRequest;

import java.util.List;

/**
 * Client applicatif vers l'API REST UniShop (Evaluation 2).
 * <p>
 * Appelle les endpoints de creation de client, de creation de commande et de
 * changement de statut. Le moteur BPMN s'appuie sur ce service pour orchestrer
 * le processus metier en temps reel.
 * <p>
 * RestClient leve automatiquement une RestClientResponseException pour les
 * codes 4xx/5xx (DefaultResponseErrorHandler), pas de gestion d'erreur manuelle necessaire.
 */
@org.springframework.stereotype.Service
public class UnishopClientService {

    private final RestClient restClient;

    public UnishopClientService(@Qualifier("unishopRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /** Cree un client via POST /api/clients et retourne son identifiant UniShop. */
    public Long creerClient(String nom, String email) {
        ClientResponse response = restClient.post()
                .uri("/api/clients")
                .body(new ClientRequest(nom, email))
                .retrieve()
                .body(ClientResponse.class);
        if (response == null || response.id() == null) {
            throw new IllegalStateException("L'API UniShop n'a pas retourne d'identifiant de client.");
        }
        return response.id();
    }

    /** Cree une commande via POST /api/commandes et retourne son identifiant UniShop. */
    public Long creerCommande(Long clientId, String modePaiement, List<LigneRequest> lignes) {
        CommandeResponse response = restClient.post()
                .uri("/api/commandes")
                .body(new CommandeRequest(clientId, modePaiement, lignes))
                .retrieve()
                .body(CommandeResponse.class);
        if (response == null || response.id() == null) {
            throw new IllegalStateException("L'API UniShop n'a pas retourne d'identifiant de commande.");
        }
        return response.id();
    }

    /** Change le statut d'une commande via PATCH /api/commandes/{id}/statut. */
    public void changerStatut(Long commandeId, String statut) {
        restClient.patch()
                .uri("/api/commandes/{id}/statut", commandeId)
                .body(new StatutRequest(statut))
                .retrieve()
                .toBodilessEntity();
    }
}
