package tn.unishop.service;

import org.junit.jupiter.api.Test;
import tn.unishop.model.LigneCommande;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculateurPrixTest {

    private final CalculateurPrix calculateur = new CalculateurPrix();

    @Test
    void calculeLeSousTotalDUneLigne() {
        assertEquals(new BigDecimal("3798.00"),
                calculateur.calculerMontantLigne(new BigDecimal("1899.00"), 2));
        assertEquals(new BigDecimal("149.70"),
                calculateur.calculerMontantLigne(new BigDecimal("49.90"), 3));
    }

    @Test
    void calculeLeTotalDeLaCommande() {
        List<LigneCommande> lignes = List.of(
                new LigneCommande(1, 1, "Ordinateur portable", 1, new BigDecimal("1899.00")),
                new LigneCommande(1, 2, "Souris sans fil", 2, new BigDecimal("49.90")));

        TotalCommande total = calculateur.calculerTotal(lignes);

        assertEquals(new BigDecimal("1998.80"), total.montantTotal());
    }

    @Test
    void refuseUneQuantiteNulleOuNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> calculateur.calculerMontantLigne(new BigDecimal("10.00"), 0));
        assertThrows(IllegalArgumentException.class,
                () -> calculateur.calculerMontantLigne(new BigDecimal("10.00"), -2));
    }

    @Test
    void refuseUnPrixNegatif() {
        assertThrows(IllegalArgumentException.class,
                () -> calculateur.calculerMontantLigne(new BigDecimal("-1.00"), 1));
    }
}
