package tn.unishop.microservice.produit.exception;

public class QuantiteInvalideException extends RuntimeException {
    public QuantiteInvalideException() {
        super("Quantite invalide (doit etre strictement positive)");
    }
}
