package ar.uba.fi.ingsoft1.buffet.common.exception;

public class PurchasableNotFoundException extends RuntimeException {
    private static final String message = "Cannot delete Purchasable because it does not exist.";

    public PurchasableNotFoundException() {
        super(message);
    }

    public PurchasableNotFoundException(String customMessage) {
        super(customMessage);
    }
}
