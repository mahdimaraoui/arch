package tn.unishop.service;

import java.math.BigDecimal;

/**
 * Contrat commun aux modes de paiement (Introduce Interface).
 * Chaque mode fournit son propre comportement : le choix se fait par polymorphisme.
 */
public interface ModePaiement {

    /** Code utilise dans les requetes (CB, PAYPAL, VIREMENT). */
    String code();

    /** Valide le paiement simule du montant fourni. */
    void payer(BigDecimal montant);
}
