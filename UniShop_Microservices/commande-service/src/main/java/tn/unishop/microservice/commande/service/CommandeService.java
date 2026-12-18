package tn.unishop.microservice.commande.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tn.unishop.microservice.commande.dto.CommandeResponseDTO;
import tn.unishop.microservice.commande.dto.LigneRequestDTO;
import tn.unishop.microservice.commande.entity.Commande;
import tn.unishop.microservice.commande.entity.LigneCommande;
import tn.unishop.microservice.commande.exception.CatalogueIndisponibleException;
import tn.unishop.microservice.commande.exception.CommandeIntrouvableException;
import tn.unishop.microservice.commande.exception.LignesVidesException;
import tn.unishop.microservice.commande.exception.ProduitIntrouvableException;
import tn.unishop.microservice.commande.exception.StockInsuffisantException;
import tn.unishop.microservice.commande.repository.CommandeRepository;
import tn.unishop.microservice.commande.repository.LigneCommandeRepository;

/**
 * Service métier commandes.
 * Consomme le service produit via RestClient (produit.url, SimpleClientHttpRequestFactory)
 * et traduit les erreurs : 409 -> StockInsuffisantException, 404 -> ProduitIntrouvableException,
 * service injoignable -> CatalogueIndisponibleException (traduit en 503).
 */
@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final LigneCommandeRepository ligneRepository;
    private final RestClient produitClient;

    public CommandeService(CommandeRepository commandeRepository,
                           LigneCommandeRepository ligneRepository,
                           @Qualifier("produitClient") RestClient produitClient) {
        this.commandeRepository = commandeRepository;
        this.ligneRepository = ligneRepository;
        this.produitClient = produitClient;
    }

    @Transactional(readOnly = true)
    public List<CommandeResponseDTO> lister() {
        return commandeRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CommandeResponseDTO trouver(Long id) {
        Commande c = commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeIntrouvableException(id));
        return toDto(c);
    }

    @Transactional
    public CommandeResponseDTO creer(Long clientId, String clientNom, String clientEmail,
                                     String modePaiement, List<LigneRequestDTO> lignes) {
        if (lignes == null || lignes.isEmpty()) {
            throw new LignesVidesException();
        }

        BigDecimal total = BigDecimal.ZERO;
        for (LigneRequestDTO ligne : lignes) {
            // Appel au service produit : reserver le stock
            Map<String, Object> reservation;
            try {
                reservation = produitClient.post()
                        .uri("/api/produits/{id}/reserver", ligne.produitId())
                        .body(Map.of("quantite", ligne.quantite()))
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, (req, res) -> {
                            throw traduireErreurProduit(res.getStatusCode().value(), ligne.produitId());
                        })
                        .body(Map.class);
            } catch (ResourceAccessException e) {
                throw new CatalogueIndisponibleException(ligne.produitId());
            }
            if (reservation == null) {
                throw new CatalogueIndisponibleException(ligne.produitId());
            }

            BigDecimal prix = new BigDecimal(reservation.get("prixUnitaire").toString());
            Integer qte = Integer.valueOf(reservation.get("quantiteReservee").toString());
            total = total.add(prix.multiply(BigDecimal.valueOf(qte)));
        }

        Commande commande = new Commande(clientId, clientNom, clientEmail, modePaiement, total);
        Commande saved = commandeRepository.save(commande);

        for (LigneRequestDTO ligne : lignes) {
            ligneRepository.save(new LigneCommande(saved.getId(), ligne.produitId(),
                    ligne.quantite(), BigDecimal.TEN));
        }
        return toDto(saved);
    }

    private RuntimeException traduireErreurProduit(int status, Long produitId) {
        return switch (status) {
            case 409 -> new StockInsuffisantException(produitId);
            case 404 -> new ProduitIntrouvableException(produitId);
            default -> new CatalogueIndisponibleException(produitId);
        };
    }

    private CommandeResponseDTO toDto(Commande c) {
        return new CommandeResponseDTO(c.getId(), c.getClientId(), c.getClientNom(),
                c.getClientEmail(), c.getModePaiement(), c.getStatut(), c.getMontantTotal());
    }
}
