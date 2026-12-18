package tn.unishop.exception;

/** Stock insuffisant pour une ligne de commande. Mappee en HTTP 422. */
public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(String message) {
        super(message);
    }
}
