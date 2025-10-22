package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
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
@RequestMapping("/ingredients")
@Validated
@RequiredArgsConstructor
public class IngredientRestController {

    private final IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listIngredients() {
        List<IngredientDTO> ingredients = ingredientService.getIngredients();

        if (ingredients.isEmpty()) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("The parameters are invalid.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(ingredients);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ingredientId}")
    public ResponseEntity<IngredientDTO> getIngredientById(@PathVariable long ingredientId) {
        return ingredientService.getIngredientById(ingredientId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientDTO addNewIngredient(@NonNull @RequestBody IngredientCreateDTO data) {
        return ingredientService.createIngredient(data);
    }

    @PatchMapping("/{ingredientId}")
    public ResponseEntity<IngredientDTO> updateIngredient(
            @PathVariable long ingredientId,
            @RequestBody IngredientUpdateDTO data
    ) {
        try {
            return ingredientService.updateIngredient(ingredientId, data)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }


    @DeleteMapping("/{ingredientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredient(@PathVariable long ingredientId) {
        ingredientService.deleteIngredient(ingredientId);
    }
}
