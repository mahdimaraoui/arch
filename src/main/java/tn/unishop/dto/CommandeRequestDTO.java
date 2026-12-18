package tn.unishop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CommandeRequestDTO(

        @NotNull(message = "L'identifiant du client est obligatoire")
        @Positive(message = "L'identifiant du client doit être supérieur à 0")
        Long clientId,

        @NotBlank(message = "Le mode de paiement est obligatoire (CB, PAYPAL ou VIREMENT)")
        String modePaiement,

        @NotEmpty(message = "La commande doit contenir au moins une ligne")
        @Valid
        List<LigneCommandeRequestDTO> lignes) {
}
