package ar.uba.fi.ingsoft1.buffet.common.exception;

public class NotEnoughCreditException extends RuntimeException {
    private static final String message = "Not enough User credit to make the order.";

    public NotEnoughCreditException() {
        super(message);
    }
}
