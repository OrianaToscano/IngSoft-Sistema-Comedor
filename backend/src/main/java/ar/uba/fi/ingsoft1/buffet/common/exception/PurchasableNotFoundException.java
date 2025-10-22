package ar.uba.fi.ingsoft1.buffet.common.exception;

public class PurchasableNotFoundException extends RuntimeException {
    private static final String message = "Purchasable not found";

    public PurchasableNotFoundException() {
        super(message);
    }
}
