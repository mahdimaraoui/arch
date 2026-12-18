package tn.unishop.microservice.commande.exception;

public class LignesVidesException extends RuntimeException {
    public LignesVidesException() {
        super("La commande doit contenir au moins une ligne");
    }
}
