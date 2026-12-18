package tn.unishop.dto;

import tn.unishop.model.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CommandeResponseDTO(
        Long id,
        LocalDateTime dateCommande,
        StatutCommande statut,
        Long clientId,
        String clientNom,
        String clientEmail,
        List<LigneCommandeResponseDTO> lignes,
        BigDecimal montantTotal) {
}
