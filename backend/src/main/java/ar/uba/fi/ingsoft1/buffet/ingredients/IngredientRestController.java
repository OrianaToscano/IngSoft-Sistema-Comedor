package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/ingredients")
@Validated
@RequiredArgsConstructor
public class IngredientRestController {

    private final IngredientService ingredientService;

    // list ingredients
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<IngredientDTO> listIngredients() {
        return null;
    }

    // Get ingredient by id
    @GetMapping("/{ingredientId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<IngredientDTO> getIngredientById(
            @PathVariable long ingredientId
    ) {
        return null;
    }

    // add new ingredient
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientDTO addNewIngredient(
            @NonNull @RequestBody IngredientCreateDTO data
    ) {
        return null;
    }


    // delete ingredient
    @DeleteMapping("/{ingredientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredient(
            @PathVariable long ingredientId
    ) {
        return;
    }

    // update ingredient stock
    @PatchMapping("/{ingredientId}")
    @ResponseStatus(HttpStatus.OK)
    public IngredientDTO updateIngredient(
            @NonNull @RequestBody IngredientUpdateDTO data
    ) {
        return null;
    }
}

