package tn.unishop.microservice.commande.dto;

import java.math.BigDecimal;

public record CommandeResponseDTO(
        Long id,
        Long clientId,
        String clientNom,
        String clientEmail,
        String modePaiement,
        String statut,
        BigDecimal montantTotal) {}
