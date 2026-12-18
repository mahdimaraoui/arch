package tn.unishop.microservice.produit.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(Long produitId, Integer stock, Integer demande) {
        super("Stock insuffisant pour le produit " + produitId
                + " (stock=" + stock + ", demande=" + demande + ")");
    }
}
