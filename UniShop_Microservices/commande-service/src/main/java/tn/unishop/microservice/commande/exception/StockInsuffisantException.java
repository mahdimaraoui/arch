package tn.unishop.microservice.commande.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(Long produitId) {
        super("Stock insuffisant pour le produit : id=" + produitId);
    }
}
