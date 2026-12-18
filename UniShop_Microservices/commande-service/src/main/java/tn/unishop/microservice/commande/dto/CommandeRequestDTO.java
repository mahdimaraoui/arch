package tn.unishop.microservice.commande.dto;

import java.util.List;

public record CommandeRequestDTO(
        Long clientId,
        String clientNom,
        String clientEmail,
        String modePaiement,
        List<LigneRequestDTO> lignes) {}
