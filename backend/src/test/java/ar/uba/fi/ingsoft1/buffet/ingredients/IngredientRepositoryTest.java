package ar.uba.fi.ingsoft1.buffet.ingredients;

import io.jsonwebtoken.lang.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class IngredientRepositoryTest {

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private Ingredient cheese;
    private Ingredient hamburgerBread;
    private Ingredient mincedMeat;
    private Ingredient potato;

    @BeforeEach
    void dataSetUp() {
        cheese = new Ingredient("cheese", 1500, "g", 300);
        hamburgerBread = new Ingredient("hamburger bread", 24, "u", 5);
        mincedMeat = new Ingredient("minced meat", 1900, "g", 500);
        potato = new Ingredient("potato", 2500, "g", 500);

        testEntityManager.clear();
    }

    @Test
    void testSaveIngredient() {
        Ingredient saved = ingredientRepository.save(cheese);

        Optional<Ingredient> found = ingredientRepository.findById(saved.getId());

        assertTrue(found.isPresent());
    }

    @Test
    void testSaveIngredientAndFindItById() {
        ingredientRepository.save(potato);

        this.findIngredientAndCheckIfItWasSavedCorrectly(potato);
    }

    @Test
    void testSaveMoreThanOneIngredientAndFindEachOneById() {
        List<Ingredient> ingredients = new ArrayList<>(Collections.of(potato, hamburgerBread, cheese, mincedMeat));

        ingredientRepository.saveAll(ingredients);

        for (Ingredient ingredient : ingredients) {
            this.findIngredientAndCheckIfItWasSavedCorrectly(ingredient);
        }

        assertEquals(ingredients.size(), ingredientRepository.findAll().size());
    }

    @Test
    void testRepositoryReturnsEmptyWhenItDoesNotFindAnIngredientWithTheId() {
        Optional<Ingredient> found = ingredientRepository.findById(10L);

        assertFalse(found.isPresent());
    }

    @Test
    void testDeleteShouldRemoveTheIngredient() {
        ingredientRepository.save(potato);
        this.findIngredientAndCheckIfItWasSavedCorrectly(potato);

        Long potatoId = potato.getId();

        ingredientRepository.delete(potato);
        assertFalse(ingredientRepository.findById(potatoId).isPresent());
    }

    private void findIngredientAndCheckIfItWasSavedCorrectly(Ingredient ingredient) {
        Optional<Ingredient> optionalIngredient = ingredientRepository.findById(ingredient.getId());

        assertTrue(optionalIngredient.isPresent());
        Ingredient foundIngredient = optionalIngredient.get();
        assertTwoIngredientsAreEqual(ingredient, foundIngredient);
    }

    private static void assertTwoIngredientsAreEqual(Ingredient ingredient, Ingredient otherIngredient) {
        assertEquals(ingredient.getName(), otherIngredient.getName());
        assertEquals(ingredient.getUnit(), otherIngredient.getUnit());
        assertEquals(ingredient.getStock(), otherIngredient.getStock());
        assertEquals(ingredient.getMinimumStock(), otherIngredient.getMinimumStock());
    }
}
