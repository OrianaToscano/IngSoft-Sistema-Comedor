package ar.uba.fi.ingsoft1.buffet.common.exception;

public class NotEnoughStockException extends RuntimeException {
    private static final String message = "Not enough Ingredient stock to make the requested Product.";

    public NotEnoughStockException() {
        super(message);
    }
}
