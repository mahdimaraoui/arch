package tn.unishop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LigneCommandeRequestDTO(

        @NotNull(message = "L'identifiant du produit est obligatoire")
        @Positive(message = "L'identifiant du produit doit être supérieur à 0")
        Long produitId,

        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être strictement supérieure à 0")
        Integer quantite) {
}
