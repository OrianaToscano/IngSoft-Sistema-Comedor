package ar.uba.fi.ingsoft1.buffet.common.exception;

public class IngredientInUseException extends RuntimeException {
    private static final String message = "Cannot delete Ingredient because it is used in Products.";

    public IngredientInUseException() {
        super(message);
    }
}
