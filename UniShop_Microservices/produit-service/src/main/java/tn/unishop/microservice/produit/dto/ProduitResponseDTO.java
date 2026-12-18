package tn.unishop.microservice.produit.dto;

import java.math.BigDecimal;

public record ProduitResponseDTO(
        Long id,
        String nom,
        String description,
        BigDecimal prix,
        String categorie,
        Integer stock) {}
