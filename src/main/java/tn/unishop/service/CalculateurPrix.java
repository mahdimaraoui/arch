package tn.unishop.service;

import org.springframework.stereotype.Component;
import tn.unishop.model.LigneCommande;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Seul endroit ou le prix d'une commande est calcule.
 * Extrait de CommandeDAO/CommandeServlet (Extract Method + Extract Class) :
 * le calcul devient testable sans base de donnees ni couche web.
 */
@Component
public class CalculateurPrix {

    /** Sous-total d'une ligne : prix unitaire x quantite, arrondi au centime. */
    public BigDecimal calculerMontantLigne(BigDecimal prixUnitaire, int quantite) {
        if (prixUnitaire == null || prixUnitaire.signum() < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif.");
        }
        if (quantite < 1) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Total de la commande : somme des sous-totaux de ses lignes. */
    public TotalCommande calculerTotal(List<LigneCommande> lignes) {
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (LigneCommande ligne : lignes) {
            total = total.add(calculerMontantLigne(ligne.getPrixUnitaire(), ligne.getQuantite()));
        }
        return new TotalCommande(total);
    }
}
