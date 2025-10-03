package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public List<IngredientDTO> getIngredients() {
        return ingredientRepository.findAll().stream()
                .map(IngredientDTO::new)
                .toList();
    }

    public Optional<IngredientDTO> getIngredientById(long id) {
        return ingredientRepository.findById(id).map(IngredientDTO::new);
    }

    public IngredientDTO createIngredient(IngredientCreateDTO data) {
        return new IngredientDTO(ingredientRepository.save(data.asIngredient()));
    }

    public Optional<IngredientDTO> updateIngredient(long id, IngredientUpdateDTO updateDTO) {
        return ingredientRepository.findById(id)
                .map(updateDTO::applyTo)
                .map(ingredientRepository::save)
                .map(IngredientDTO::new);
    }

    public void deleteIngredient(long id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new IngredientNotFoundException("Ingredient not found"));
        if (ingredient.hasActiveRelationships()) {
            throw new IngredientInUseException("Ingredient is in use");
        }
        ingredientRepository.delete(ingredient);
    }
}