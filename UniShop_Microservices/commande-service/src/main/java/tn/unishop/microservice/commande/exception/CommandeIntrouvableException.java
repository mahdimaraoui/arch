package tn.unishop.microservice.commande.exception;

public class CommandeIntrouvableException extends RuntimeException {
    public CommandeIntrouvableException(Long id) {
        super("Commande introuvable : id=" + id);
    }
}
