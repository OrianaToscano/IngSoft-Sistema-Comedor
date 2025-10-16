package ar.uba.fi.ingsoft1.buffet.common.exception;

public class PurchasableInUseException extends RuntimeException {
    private static final String message = "Cannot delete Purchasable because it is in use.";

    public PurchasableInUseException() {
        super(message);
    }
}
