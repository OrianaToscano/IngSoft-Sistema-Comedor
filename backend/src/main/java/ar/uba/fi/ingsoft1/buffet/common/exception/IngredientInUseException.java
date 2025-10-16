package ar.uba.fi.ingsoft1.buffet.common.exception;

public class IngredientInUseException extends RuntimeException {
    private static final String message = "Ingredient is in use";

    public IngredientInUseException() {
        super(message);
    }
}
