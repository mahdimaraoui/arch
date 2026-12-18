package tn.unishop.mapper;

import org.springframework.stereotype.Component;
import tn.unishop.dto.CommandeResponseDTO;
import tn.unishop.dto.LigneCommandeResponseDTO;
import tn.unishop.model.Client;
import tn.unishop.model.Commande;
import tn.unishop.model.LigneCommande;
import tn.unishop.service.CalculateurPrix;

import java.util.List;

@Component
public class CommandeMapper {

    private final CalculateurPrix calculateurPrix;

    public CommandeMapper(CalculateurPrix calculateurPrix) {
        this.calculateurPrix = calculateurPrix;
    }

    public CommandeResponseDTO toResponse(Commande commande, Client client, List<LigneCommande> lignes) {
        List<LigneCommandeResponseDTO> lignesDto = lignes.stream()
                .map(ligne -> new LigneCommandeResponseDTO(
                        (long) ligne.getProduitId(),
                        ligne.getProduitNom(),
                        ligne.getQuantite(),
                        ligne.getPrixUnitaire(),
                        calculateurPrix.calculerMontantLigne(ligne.getPrixUnitaire(), ligne.getQuantite())))
                .toList();

        return new CommandeResponseDTO(
                (long) commande.getId(),
                commande.getDateCommande(),
                commande.getStatut(),
                (long) commande.getClientId(),
                client != null ? client.getNom() : null,
                client != null ? client.getEmail() : null,
                lignesDto,
                commande.getMontantTotal());
    }
}
