package tn.unishop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequestDTO(

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 120, message = "Le nom doit contenir au maximum 120 caractères")
        String nom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email doit être une adresse valide")
        @Size(max = 180, message = "L'email doit contenir au maximum 180 caractères")
        String email) {
}
