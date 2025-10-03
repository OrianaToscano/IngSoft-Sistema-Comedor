package ar.uba.fi.ingsoft1.buffet.common.exception;

public class PurchasableNotFoundException extends RuntimeException {
    public PurchasableNotFoundException(String message) {
        super(message);
    }
}
