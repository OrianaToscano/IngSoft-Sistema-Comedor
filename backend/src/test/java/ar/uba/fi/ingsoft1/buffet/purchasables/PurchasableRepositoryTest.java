package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class PurchasableRepositoryTest {

    @Autowired
    private PurchasableRepository purchasableRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private Purchasable hamburger;
    private Purchasable frenchFries;

    @BeforeEach
    void dataSetUp() {
        List<Ingredient> ingredients = ingredientRepository.saveAll(new ArrayList<>(List.of(
                new Ingredient("cheese", 1500, "g", 300),
                new Ingredient("hamburger bread", 24, "u", 5),
                new Ingredient("minced meat", 1900, "g", 500),
                new Ingredient("potato", 2500, "g", 500)
        )));

        long cheeseId = ingredients.get(0).getId();
        long hamburgerBreadId = ingredients.get(1).getId();
        long meatId = ingredients.get(2).getId();
        long potatoId = ingredients.get(3).getId();

        hamburger = new Product("hamburger", "chesseburger", "lunch",  10000.00f, "url", Map.of(
                cheeseId, 200,
                hamburgerBreadId, 2,
                meatId, 100
        ));

        frenchFries = new Product("french fries", "classic french fries", "lunch", 2000.00f, "url", Map.of(
                potatoId, 200
        ));

        testEntityManager.clear();
    }

    @Test
    void testSaveProduct() {
        Purchasable saved = purchasableRepository.save(hamburger);

        Optional<Purchasable> found = purchasableRepository.findById(saved.getId());

        assertTrue(found.isPresent());
    }

    @Test
    void testSaveCombo() {
        Purchasable hamburgerFries = this.createCombo();
        Purchasable saved = purchasableRepository.save(hamburgerFries);

        Optional<Purchasable> found = purchasableRepository.findById(saved.getId());

        assertTrue(found.isPresent());
    }

    @Test
    void testSaveProductAndFindItById() {
        purchasableRepository.save(hamburger);

        this.findPurchasableAndCheckIfItWasSavedCorrectly(hamburger);
    }

    @Test
    void testSaveComboAndFindItById() {
        Purchasable combo = this.createCombo();
        purchasableRepository.save(combo);

        this.findPurchasableAndCheckIfItWasSavedCorrectly(combo);
    }

    @Test
    void testDeletingAProductRemovesItFromTheDatabase() {
        this.confirmDeletionCorrectly(frenchFries);
    }

    @Test
    void testDeletingAComboRemovesItFromTheDatabase() {
        Purchasable combo = this.createCombo();
        this.confirmDeletionCorrectly(combo);
    }

    @Test
    void testUpdatingAProductCorrectlyModifiesPrice() {
        purchasableRepository.save(hamburger);
        float oldPrice = hamburger.getPrice();
        float newPrice = oldPrice * 2;

        hamburger.setPrice(newPrice);
        assertEquals(newPrice, hamburger.getPrice());
    }


    private void saveAllProducts() {
        purchasableRepository.save(hamburger);
        purchasableRepository.save(frenchFries);
    }

    private Purchasable createCombo() {
        this.saveAllProducts();

        Map<Long, Integer> componentAmount = new HashMap<>();

        componentAmount.put(hamburger.getId(), 1);
        componentAmount.put(frenchFries.getId(), 1);

        return new Combo("hamburger + french fries", "cheeseburger with french fries", "lunch", 11000.00f, "url", componentAmount);
    }

    private void findPurchasableAndCheckIfItWasSavedCorrectly(Purchasable purchasable) {
        Optional<Purchasable> optionalPurchasable = purchasableRepository.findById(purchasable.getId());

        assertTrue(optionalPurchasable.isPresent());
        Purchasable foundPurchasable = optionalPurchasable.get();
        assertTwoPurchasablesAreEqual(purchasable, foundPurchasable);
    }

    private static void assertTwoPurchasablesAreEqual(Purchasable purchasable, Purchasable otherPurchasable) {
        assertEquals(purchasable.getName(), otherPurchasable.getName());
        assertEquals(purchasable.getCategory(), otherPurchasable.getCategory());
        assertEquals(purchasable.getDescription(), otherPurchasable.getDescription());
        assertEquals(purchasable.getPrice(), otherPurchasable.getPrice());
    }

    private void confirmDeletionCorrectly(Purchasable purchasable) {
        purchasableRepository.save(purchasable);
        this.findPurchasableAndCheckIfItWasSavedCorrectly(purchasable);

        Long purchasableId = purchasable.getId();

        purchasableRepository.delete(purchasable);
        assertFalse(purchasableRepository.findById(purchasableId).isPresent());
    }
}
