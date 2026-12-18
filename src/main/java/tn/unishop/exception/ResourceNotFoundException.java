package tn.unishop.exception;

/** Ressource metier inexistante (produit, client, commande). Mappee en HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
