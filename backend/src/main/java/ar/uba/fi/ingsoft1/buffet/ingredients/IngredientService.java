package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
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
                .filter(Ingredient::isActive)
                .map(IngredientDTO::new)
                .toList();
    }

    public Optional<IngredientDTO> getIngredientById(long id) {

        Optional<Ingredient> ingredient = ingredientRepository.findById(id);

        if (cannotFindIngredient(ingredient)) {
            throw new PurchasableNotFoundException();
        }

        return ingredient.map(IngredientDTO::new);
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
        IngredientDTO ingredientDTO = getIngredientById(id).get();

        if (isIngredientDependentOnProducts(id)) {
            throw new IngredientInUseException();
        }

        logicallyDeleteIngredient(ingredientDTO);
    }

    private boolean cannotFindIngredient(Optional<Ingredient> ingredient) {
        return !(ingredient.isPresent() && ingredient.get().isActive());
    }

    private void logicallyDeleteIngredient(IngredientDTO ingredientDTO) {
        ingredientRepository.findById(ingredientDTO.id())
                .map( ingredient -> {
                    ingredient.logicallyDelete();
                    return ingredient;
                })
                .map(ingredientRepository::save);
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