package tn.unishop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.unishop.model.Client;
import tn.unishop.model.LigneCommande;

import java.util.List;

/** Genere la facture textuelle d'une commande (Extract Class : responsabilite presentation). */
@Service
public class FactureService {

    private static final Logger log = LoggerFactory.getLogger(FactureService.class);

    public void genererEtAfficher(long commandeId, Client client,
                                  List<LigneCommande> lignes, TotalCommande total) {
        StringBuilder facture = new StringBuilder();
        facture.append("FACTURE UniShop #").append(commandeId)
                .append(" - Client : ").append(client.getNom())
                .append(" <").append(client.getEmail()).append(">");
        for (LigneCommande ligne : lignes) {
            facture.append(" | ").append(ligne.getProduitNom())
                    .append(" x").append(ligne.getQuantite())
                    .append(" @ ").append(ligne.getPrixUnitaire()).append(" TND");
        }
        facture.append(" | TOTAL : ").append(total.montantTotal()).append(" TND");
        log.info("{}", facture);
    }
}
