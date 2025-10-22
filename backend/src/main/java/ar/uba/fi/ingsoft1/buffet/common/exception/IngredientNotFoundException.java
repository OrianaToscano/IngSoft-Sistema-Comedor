package ar.uba.fi.ingsoft1.buffet.common.exception;

public class IngredientNotFoundException extends RuntimeException {
    private static final String message = "Ingredient not found";

    public IngredientNotFoundException() {
        super(message);
    }
}
