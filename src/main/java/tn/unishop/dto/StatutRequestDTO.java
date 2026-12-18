package tn.unishop.dto;

import jakarta.validation.constraints.NotNull;
import tn.unishop.model.StatutCommande;

public record StatutRequestDTO(

        @NotNull(message = "Le statut est obligatoire")
        StatutCommande statut) {
}
