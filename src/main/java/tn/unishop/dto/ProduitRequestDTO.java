package tn.unishop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProduitRequestDTO(

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 120, message = "Le nom doit contenir au maximum 120 caractères")
        String nom,

        @Size(max = 2000, message = "La description doit contenir au maximum 2000 caractères")
        String description,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.00", message = "Le prix doit être supérieur ou égal à 0")
        @Digits(integer = 8, fraction = 2, message = "Le prix doit avoir au maximum 8 chiffres entiers et 2 décimales")
        BigDecimal prix,

        @NotBlank(message = "La catégorie est obligatoire")
        @Size(max = 80, message = "La catégorie doit contenir au maximum 80 caractères")
        String categorie,

        @NotNull(message = "Le stock est obligatoire")
        @PositiveOrZero(message = "Le stock doit être supérieur ou égal à 0")
        Integer stock) {
}
