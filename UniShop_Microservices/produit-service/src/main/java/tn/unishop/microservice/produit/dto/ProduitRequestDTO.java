package tn.unishop.microservice.produit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProduitRequestDTO(
        @NotBlank @Size(max = 120) String nom,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2) BigDecimal prix,
        @NotBlank @Size(max = 80) String categorie,
        @NotNull @PositiveOrZero Integer stock) {}
