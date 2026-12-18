package tn.unishop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Commande de la table {@code commande}. */
public class Commande {

    private int id;
    private int clientId;
    private LocalDateTime dateCommande;
    private StatutCommande statut;
    private BigDecimal montantTotal;

    public Commande() {
    }

    public Commande(int id, int clientId, LocalDateTime dateCommande,
                    StatutCommande statut, BigDecimal montantTotal) {
        this.id = id;
        this.clientId = clientId;
        this.dateCommande = dateCommande;
        this.statut = statut;
        this.montantTotal = montantTotal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }
}
