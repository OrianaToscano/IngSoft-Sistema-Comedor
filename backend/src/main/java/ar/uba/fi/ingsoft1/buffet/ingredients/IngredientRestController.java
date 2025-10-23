package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/ingredients")
@Validated
@RequiredArgsConstructor
public class IngredientRestController {

    private final IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<JsonResponse> listIngredients() {
        List<IngredientDTO> ingredients = ingredientService.getIngredients();

        if (ingredients.isEmpty()) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("The parameters are invalid.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(ingredients);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ingredientId}")
    public ResponseEntity<JsonResponse> getIngredientById(@PathVariable long ingredientId) {
        Optional<IngredientDTO> ingredient = ingredientService.getIngredientById(ingredientId);

        if (ingredient.isEmpty()) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Purchasable not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(List.of(ingredient));
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<JsonResponse> createIngredient(
            @NonNull @RequestBody IngredientCreateDTO data
    ) {
        try {
            IngredientDTO savedIngredient = ingredientService.createIngredient(data);

            URI locationHeader = URI.create("/ingredients/" + savedIngredient.id());
            JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Ingredient created successfully.");

            return ResponseEntity.created(locationHeader).body(response);

        } catch (Exception e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request body.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PatchMapping("/{ingredientId}")
    public ResponseEntity<JsonResponse> updateIngredient(
            @PathVariable long ingredientId,
            @RequestBody IngredientUpdateDTO data
    ) {
        try {
            if (data == null || data.stock().isEmpty()) {
                JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request body");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            ingredientService.updateIngredient(ingredientId, data);

            JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Stock updated successfully");
            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Stock must be equal or greater than zero.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        } catch (IngredientNotFoundException e) {
            throw new OpenApiResourceNotFoundException(e.getMessage());
        }
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<JsonResponse> deleteIngredient(
            @PathVariable long ingredientId
    ) {
        try {
            ingredientService.deleteIngredient(ingredientId);
        } catch (IngredientInUseException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Cannot delete Ingredient because it is used in Products.");
            response.buildField("dependentProductsIds", ingredientService.getIngredientDependentProductsIds(ingredientId));
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (IngredientNotFoundException e) {
            throw new OpenApiResourceNotFoundException(e.getMessage());
        }
        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Ingredient deleted successfully");
        return ResponseEntity.ok().body(response);
    }
}
