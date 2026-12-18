package tn.unishop.exception;

/** Parametre ou valeur metier invalide (mode de paiement inconnu, doublon de ligne...). Mappee en HTTP 400. */
public class RequeteInvalideException extends RuntimeException {

    public RequeteInvalideException(String message) {
        super(message);
    }
}
