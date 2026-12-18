package tn.unishop.service;

import java.math.BigDecimal;
import java.util.Objects;

/** Resultat d'un calcul de prix : montant total de la commande en TND. */
public record TotalCommande(BigDecimal montantTotal) {

    public TotalCommande {
        Objects.requireNonNull(montantTotal, "montantTotal");
    }
}
