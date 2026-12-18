package tn.unishop.microservice.produit.exception;

public class ProduitIntrouvableException extends RuntimeException {
    public ProduitIntrouvableException(Long id) {
        super("Produit introuvable : id=" + id);
    }
}
