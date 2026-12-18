package tn.unishop.microservice.commande.exception;

public class CatalogueIndisponibleException extends RuntimeException {
    public CatalogueIndisponibleException(Long produitId) {
        super("Catalogue indisponible pour le produit : id=" + produitId);
    }
}
