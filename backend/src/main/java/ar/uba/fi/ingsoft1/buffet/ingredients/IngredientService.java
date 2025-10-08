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

    public Optional<IngredientDTO> updateIngredient(Long id, IngredientUpdateDTO updateDTO) {
    return ingredientRepository.findById(id)
            .map(ingredient -> {
                updateDTO.applyTo(ingredient); 
                ingredientRepository.save(ingredient);
                return new IngredientDTO(ingredient);
            });
}

    public void deleteIngredient(long id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new IngredientNotFoundException("Ingredient not found"));
        if (isIngredientDependentOnProducts(id)) {
            throw new IngredientInUseException("Ingredient is in use");
        }
        ingredientRepository.delete(ingredient);
    }

    public List<Long> getIngredientDependentProductsIds(long id) {
        // TODO
        //  returns a list with the id of each product that depends on the ingredient of the given id
        return null;
    }

    private boolean isIngredientDependentOnProducts(long id) {
        // TODO
        //  checks if the ingredient is dependent on any product
        return false;
    }
}