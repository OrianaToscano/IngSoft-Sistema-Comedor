package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableRepository;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class IngredientServiceTest {
    private static final String INGREDIENT_NOT_FOUND_MSG = "Ingredient not found";
    private static final String INGREDIENT_IN_USE_MSG = "Cannot delete Ingredient because it is used in Products.";

    @MockitoBean
    private JavaMailSender javaMailSender;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private PurchasableRepository purchasableRepository;

    @Autowired
    private IngredientService ingredientService;

    private List<Ingredient> ingredients;

    @BeforeEach
    void dataSetUp() {
        ingredientRepository.deleteAll();

        ingredients = new ArrayList<>(Arrays.asList(
                new Ingredient("ingredient 1", 10, "u", 5),
                new Ingredient("ingredient 2", 1220, "ml", 100),
                new Ingredient("ingredient 3", 440, "cc", 430)
        ));

        ingredientRepository.saveAll(ingredients);
    }

    @Test
    void testGetAllIngredients() {
        List<IngredientDTO> foundIngredients = ingredientService.getIngredients();

        assertEquals(ingredients.size(), foundIngredients.size());

        for (int i = 0; i < ingredients.size(); i++) {
            assertIngredientIsEqualToAnIngredientDTO(ingredients.get(i), foundIngredients.get(i));
        }
    }

    @Test
    void testGetOneIngredientById() {
        long ingredientId = ingredients.getFirst().getId();
        Optional<IngredientDTO> found = ingredientService.getIngredientById(ingredientId);

        assertTrue(found.isPresent());
        IngredientDTO foundIngredient = found.get();
        assertIngredientIsEqualToAnIngredientDTO(ingredients.getFirst(), foundIngredient);
    }

    @Test
    void testCannotGetANonexistentIngredient() {
        long nonexistentId = 10L;
        boolean notFoundWasThrown;

        try {
            ingredientService.getIngredientById(nonexistentId);
            notFoundWasThrown = false;
        } catch (IngredientNotFoundException e) {
            assertEquals(INGREDIENT_NOT_FOUND_MSG, e.getMessage());
            notFoundWasThrown = true;
        }

        assertTrue(notFoundWasThrown);
    }

    @Test
    void testCreateANewIngredient() {
        Ingredient lettuce = new Ingredient("lettuce", 20, "u", 10);
        IngredientCreateDTO lettuceDTO = new IngredientCreateDTO(lettuce.getName(), lettuce.getStock(), lettuce.getUnit(), lettuce.getMinimumStock());
        IngredientDTO savedLettuce = ingredientService.createIngredient(lettuceDTO);

        assertIngredientIsEqualToAnIngredientDTO(lettuce, savedLettuce);
    }

    @Test
    void testUpdateTheStockOfAnIngredient() {
        Ingredient ingredient = ingredients.getFirst();
        Integer ingredientStock = ingredient.getStock();
        Integer addedStock = 20;

        IngredientUpdateDTO updateDTO = new IngredientUpdateDTO(Optional.of(addedStock));
        Optional<IngredientDTO> updated = ingredientService.updateIngredient(ingredient.getId(), updateDTO);
        assertTrue(updated.isPresent());

        IngredientDTO updatedIngredient = updated.get();

        assertEquals(addedStock+ingredientStock, updatedIngredient.stock());
        assertNotEquals(addedStock+ingredientStock, ingredient.getStock());
        assertNotEquals(ingredientStock, updatedIngredient.stock());

        ingredient.setStock(ingredientStock+addedStock);
        assertIngredientIsEqualToAnIngredientDTO(ingredient, updatedIngredient);
    }

    @Test
    void testIfTheStockIsNotSpecifiedWhenUpdatingNothingChangesInTheUpdatedIngredient() {
        Ingredient ingredient = ingredients.getFirst();
        Integer ingredientStock = ingredient.getStock();

        IngredientUpdateDTO updateDTO = new IngredientUpdateDTO(Optional.empty());
        Optional<IngredientDTO> updated = ingredientService.updateIngredient(ingredient.getId(), updateDTO);
        assertTrue(updated.isPresent());

        IngredientDTO updatedIngredient = updated.get();

        assertEquals(ingredientStock, updatedIngredient.stock());
        assertEquals(ingredientStock, ingredient.getStock());

        assertIngredientIsEqualToAnIngredientDTO(ingredient, updatedIngredient);
    }

    @Test
    void testCorrectlyDeletingAnIngredient() {
        long ingredientId = ingredients.getLast().getId();

        this.deleteAnExistingIngredient(ingredientId);
    }

    @Test
    void testDeleteAllIngredientsSoNoIngredientExistAnymore() {
        for (Ingredient ingredient : ingredients) {
            long ingredientId = ingredient.getId();

            this.deleteAnExistingIngredient(ingredientId);
        }

        List<IngredientDTO> storedIngredients = ingredientService.getIngredients();

        assertEquals(0, storedIngredients.size());
    }

    @Test
    void testCannotDeleteANonexistentIngredient() {
        long nonexistentId = 10L;
        boolean notFoundWasThrown;

        try {
            ingredientService.deleteIngredient(nonexistentId);
            notFoundWasThrown = false;
        } catch (IngredientNotFoundException e) {
            assertEquals(INGREDIENT_NOT_FOUND_MSG, e.getMessage());
            notFoundWasThrown = true;
        }

        assertTrue(notFoundWasThrown);
    }

    @Test
    void testCannotDeleteAnIngredientThatIsBeingUsedToMakeProducts() {
        Ingredient ingredient = ingredients.getLast();
        createOneIngredientProduct(ingredient);
        boolean inUseWasThrown;

        try {
            ingredientService.deleteIngredient(ingredient.getId());
            inUseWasThrown = false;
        } catch (IngredientInUseException e) {
            assertEquals(INGREDIENT_IN_USE_MSG, e.getMessage());
            inUseWasThrown = true;
        }

        assertTrue(inUseWasThrown);
    }

    @Test
    void testGetProductIdThatKeepsTheIngredientFromBeingDeleted() {
        Ingredient ingredient = ingredients.getFirst();
        Purchasable product = this.createOneIngredientProduct(ingredient);

        List<Long> retrievedPurchasableIds = ingredientService.getIngredientDependentProductsIds(ingredient.getId());
        assertEquals(1, retrievedPurchasableIds.size());

        long dependentProductId = retrievedPurchasableIds.getFirst();
        assertEquals(dependentProductId, product.getId());
    }

    @Test
    void testANonDependedOnIngredientHasNoDependentProducts() {
        Ingredient ingredient = ingredients.getFirst();

        List<Long> retrievedPurchasableIds = ingredientService.getIngredientDependentProductsIds(ingredient.getId());
        assertEquals(0, retrievedPurchasableIds.size());
    }

    private void deleteAnExistingIngredient(long ingredientId) {
        ingredientService.deleteIngredient(ingredientId);
        assertThrows(IngredientNotFoundException.class, () -> ingredientService.getIngredientById(ingredientId));
    }

    private Purchasable createOneIngredientProduct(Ingredient ingredient) {
        return purchasableRepository.save(new Product("generic name", "generic description", "generic category", 123.4f, "url", Map.of(ingredient.getId(), 1)));
    }

    private static void assertIngredientIsEqualToAnIngredientDTO(Ingredient ingredient, IngredientDTO foundIngredient) {
        assertEquals(ingredient.getName(), foundIngredient.name());
        assertEquals(ingredient.getUnit(), foundIngredient.unit());
        assertEquals(ingredient.getStock(), foundIngredient.stock());
        assertEquals(ingredient.getMinimumStock(), foundIngredient.minimumStock());
    }
}
