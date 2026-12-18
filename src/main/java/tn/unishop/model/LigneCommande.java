package tn.unishop.model;

import java.math.BigDecimal;

/**
 * Ligne d'une commande (table {@code lignecommande}).
 * {@code produitNom} est une donnee de lecture issue de la jointure avec produit.
 */
public class LigneCommande {

    private int commandeId;
    private int produitId;
    private String produitNom;
    private int quantite;
    private BigDecimal prixUnitaire;

    public LigneCommande() {
    }

    public LigneCommande(int commandeId, int produitId, String produitNom,
                         int quantite, BigDecimal prixUnitaire) {
        this.commandeId = commandeId;
        this.produitId = produitId;
        this.produitNom = produitNom;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public int getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(int commandeId) {
        this.commandeId = commandeId;
    }

    public int getProduitId() {
        return produitId;
    }

    public void setProduitId(int produitId) {
        this.produitId = produitId;
    }

    public String getProduitNom() {
        return produitNom;
    }

    public void setProduitNom(String produitNom) {
        this.produitNom = produitNom;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }
}
