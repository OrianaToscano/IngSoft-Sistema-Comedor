package ar.uba.fi.ingsoft1.buffet.common.exception;

public class PurchasableInUseException extends RuntimeException {
    // salta cuando se quiere borrar un purchasable con referencias a otros elementos (está en uso)
    public PurchasableInUseException(String message) {
        super(message);
    }
}
