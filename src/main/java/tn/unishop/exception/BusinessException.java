package tn.unishop.exception;

/** Regle metier non respectee (suppression interdite, etc.). Mappee en HTTP 409. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
