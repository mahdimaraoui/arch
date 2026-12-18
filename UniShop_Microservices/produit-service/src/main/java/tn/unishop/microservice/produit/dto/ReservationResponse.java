package tn.unishop.microservice.produit.dto;

import java.math.BigDecimal;

public record ReservationResponse(
        Long produitId,
        Integer quantiteReservee,
        BigDecimal prixUnitaire) {}
