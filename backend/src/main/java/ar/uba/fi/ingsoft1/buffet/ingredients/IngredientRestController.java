package ar.uba.fi.ingsoft1.buffet.ingredients;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/purchasables")
@Validated
@RequiredArgsConstructor
public class IngredientRestController {

    private final IngredientService ingredientService;

    // list ingredients
    //@GetMapping

    // Get ingredient by id
    //@GetMapping("/{ingredientId}")

    // add new ingredient
    //@PostMapping

    // delete ingredient
    //@DeleteMapping("/{ingredientId}")

    // update ingredient stock
    //@PatchMapping("/{ingredientId}")
}

