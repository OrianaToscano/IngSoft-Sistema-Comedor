package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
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
public class PurchasableServiceTest {
    private static final String PURCHASABLE_NOT_FOUND_MSG = "Cannot delete Purchasable because it does not exist.";
    private static final String PURCHASABLE_IN_USE_MSG = "Cannot delete Purchasable because it is in use.";

    @MockitoBean
    private JavaMailSender javaMailSender;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @Autowired
    private PurchasableService purchasableService;

    @Autowired
    private PurchasableRepository purchasableRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    private List<Ingredient> ingredients;
    private List<Product> products;
    private List<Combo> combos;
    private List<Purchasable> purchasables;

    @BeforeEach
    void dataSetUp() {
        purchasableRepository.deleteAll();
        ingredientRepository.deleteAll();

        ingredients = ingredientRepository.saveAll(new ArrayList<>(List.of(
                new Ingredient("cheese", 1500, "g", 300),
                new Ingredient("hamburger bread", 24, "u", 5),
                new Ingredient("minced meat", 1900, "g", 500),
                new Ingredient("potato", 2500, "g", 500),
                new Ingredient("tomato", 2000, "g", 600),
                new Ingredient("lettuce", 30, "u", 10)
        )));

        long cheeseId = ingredients.get(0).getId();
        long hamburgerBreadId = ingredients.get(1).getId();
        long meatId = ingredients.get(2).getId();
        long potatoId = ingredients.get(3).getId();
        long tomatoId = ingredients.get(4).getId();
        long lettuceId = ingredients.get(5).getId();

        products = purchasableRepository.saveAll(new ArrayList<>(List.of(
                new Product("cheeseburger", "one burger with two cheese slices, the perfect combination!", "burger", 11000.0f, "url", Map.of(
                        cheeseId, 20,
                        hamburgerBreadId, 2,
                        meatId, 100
                )),
                new Product("vegetals hamburger", "one burger with two tomato slices and two lettuce leaves! (non-vegetarian)", "burger", 10000.0f, "url", Map.of(
                        hamburgerBreadId, 2,
                        meatId, 100,
                        tomatoId, 30,
                        lettuceId, 2
                )),
                new Product("french fries", "a normal sized portion of french fries!", "side", 2299.99f, "url", Map.of(
                        potatoId, 200
                ))
        )));

        long cheeseburgerId = products.get(0).getId();
        long vegetalBurgerId = products.get(1).getId();
        long frenchFriesId = products.get(2).getId();

        combos = purchasableRepository.saveAll(new ArrayList<>(List.of(
                new Combo("cheeseburger + french fries", "the perfect combination!", "combo", 12999.99f, "url",  Map.of(
                        cheeseburgerId, 1,
                        frenchFriesId, 1
                )),
                new Combo("two vegetal burgers with fries", "the perfect combo to share with anyone!", "combo", 19999.99f, "url", Map.of(
                        vegetalBurgerId, 2,
                        frenchFriesId, 2
                ))
        )));

        purchasables = new ArrayList<>(products);
        purchasables.addAll(combos);
    }

    @Test
    void testGetAllPurchasables() {
        List<PurchasableDTO> foundPurchasables = purchasableService.getPurchasables();

        assertEquals(purchasables.size(), foundPurchasables.size());

        for (int i = 0; i < purchasables.size(); i++) {
            assertPurchasableIsEqualToAPurchasableDTO(purchasables.get(i), foundPurchasables.get(i));
        }
    }

    @Test
    void testGetOnePurchasableById() {
        Purchasable purchasable = purchasables.getFirst();

        PurchasableDTO foundPurchasable = this.findPurchasableInDatabaseByItsId(purchasable);
        assertPurchasableIsEqualToAPurchasableDTO(purchasable, foundPurchasable);
    }

    @Test
    void testCanGetOneProductByItsId() {
        Purchasable product = products.getFirst();

        PurchasableDTO foundProduct = this.findPurchasableInDatabaseByItsId(product);
        assertPurchasableIsEqualToAPurchasableDTO(product, foundProduct);
    }

    @Test
    void testCanGetOneComboByItsId() {
        Purchasable combo = combos.getLast();

        PurchasableDTO foundCombo = this.findPurchasableInDatabaseByItsId(combo);
        assertPurchasableIsEqualToAPurchasableDTO(combo, foundCombo);
    }

    @Test
    void testCannotGetANonexistentPurchasable() {
        long nonexistentId = 10L;
        boolean thrownException;

        try{
            purchasableService.getPurchasableById(nonexistentId);
            thrownException = false;
        } catch (PurchasableNotFoundException e) {
            thrownException = true;
            assertEquals(PURCHASABLE_NOT_FOUND_MSG, e.getMessage());
        }

        assertTrue(thrownException);
    }

    @Test
    void testCreateANewProduct() {
        Map<Long, Integer> productIngredients = Map.of(
                ingredients.get(4).getId(), 120,
                ingredients.get(5).getId(), 4
        );
        Purchasable salad = new Product("classic salad", "lettuce and tomato salad", "salad", 8000.0f, "url", productIngredients);

        ProductCreateDTO saladDTO = new ProductCreateDTO(salad.getName(), salad.getDescription(), salad.getCategory(), salad.getPrice(), "url", productIngredients);
        PurchasableDTO savedSalad = purchasableService.createPurchasable(saladDTO);

        assertPurchasableIsEqualToAPurchasableDTO(salad, savedSalad);
    }

    @Test
    void testCreateANewCombo() {
        Map<Long, Integer> comboProducts = Map.of(
                products.get(0).getId(), 1,
                products.get(1).getId(), 1
        );
        Purchasable doubleBurger = new Combo("double burger combo", "cheeseburger and vegetals burger", "combo", 17999.99f, "url", comboProducts);

        ComboCreateDTO doubleBurgerDTO = new ComboCreateDTO(doubleBurger.getName(), doubleBurger.getDescription(), doubleBurger.getCategory(), doubleBurger.getPrice(), "url", comboProducts);
        PurchasableDTO savedDoubleBurger = purchasableService.createPurchasable(doubleBurgerDTO);

        assertPurchasableIsEqualToAPurchasableDTO(doubleBurger, savedDoubleBurger);
    }

    @Test
    void testUpdateThePriceOfAPurchasable() {
        Purchasable purchasable = purchasables.getFirst();
        Float purchasablePrice = purchasable.getPrice();
        Float newPrice = purchasablePrice * 1.2f;

        PurchasableUpdateDTO updateDTO = new PurchasableUpdateDTO(Optional.of(newPrice));
        Optional<PurchasableDTO> updated = purchasableService.updatePurchasable(purchasable.getId(), updateDTO);
        assertTrue(updated.isPresent());

        PurchasableDTO updatedPurchasable = updated.get();

        assertEquals(newPrice, updatedPurchasable.price());
        assertNotEquals(newPrice, purchasable.getPrice());
        assertNotEquals(purchasablePrice, updatedPurchasable.price());

        purchasable.setPrice(newPrice);
        assertPurchasableIsEqualToAPurchasableDTO(purchasable, updatedPurchasable);
    }

    @Test
    void testUpdatePriceFailsIfPriceSmallerThanZero() {
        Purchasable purchasable = purchasables.getFirst();
        Float purchasablePrice = purchasable.getPrice();
        Float newPrice = -purchasablePrice;

        PurchasableUpdateDTO updateDTO = new PurchasableUpdateDTO(Optional.of(newPrice));

        assertThrows(IllegalArgumentException.class, () -> purchasableService.updatePurchasable(purchasable.getId(), updateDTO));
    }

    @Test
    void testCorrectlyDeletingAPurchasable() {
        long purchasableId = purchasables.getLast().getId();


        this.deleteAnExistingPurchasable(purchasableId);
    }

    @Test
    void testDeleteAllPurchasablesSoNoPurchasablesExistAnymore() {
        for (Purchasable purchasable : combos) {
            long purchasableId = purchasable.getId();
            this.deleteAnExistingPurchasable(purchasableId);
        }

        for (Purchasable purchasable : products) {
            long purchasableId = purchasable.getId();
            this.deleteAnExistingPurchasable(purchasableId);
        }

        List<PurchasableDTO> storedPurchasables = purchasableService.getPurchasables();

        assertEquals(0, storedPurchasables.size());
    }

    @Test
    void testCannotDeleteANonexistentPurchasable() {
        long nonexistentId = 10L;
        boolean notFoundWasThrown;

        try {
            purchasableService.deletePurchasable(nonexistentId);
            notFoundWasThrown = false;
        } catch (PurchasableNotFoundException e) {
            assertEquals(PURCHASABLE_NOT_FOUND_MSG, e.getMessage());
            notFoundWasThrown = true;
        }

        assertTrue(notFoundWasThrown);
    }

    @Test
    void testCannotDeleteAProductThatIsBeingUsedToMakeCombos() {
        Product cheeseburguer = products.getFirst();
        boolean inUseWasThrown;

        try {
            purchasableService.deletePurchasable(cheeseburguer.getId());
            inUseWasThrown = false;
        } catch (PurchasableInUseException e) {
            assertEquals(PURCHASABLE_IN_USE_MSG, e.getMessage());
            inUseWasThrown = true;
        }

        assertTrue(inUseWasThrown);
    }

    @Test
    void testGetComboIdThatKeepsTheProductFromBeingDeleted() {
        Product fries = products.getLast();

        List<Long> retrievedComboIds = purchasableService.getProductDependentCombosIds(fries.getId());
        assertEquals(2, retrievedComboIds.size());

        Combo cheeseburgerWithFries = combos.getFirst();
        Combo vegetalsBurgerWithFries = combos.getLast();
        Set<Long> savedCombosIds = Set.of(cheeseburgerWithFries.getId(), vegetalsBurgerWithFries.getId());

        for (Long comboId : retrievedComboIds) {
            assertTrue(savedCombosIds.contains(comboId));
        }
    }

    @Test
    void testANonDependedOnProductHasNoDependentCombos() {
        Product product = new Product("new product", "some description", "some category", 1.01f, "url", Map.of(ingredients.getFirst().getId(), 1));
        Product savedProduct = purchasableRepository.save(product);

        List<Long> retrievedCombosIds = purchasableService.getProductDependentCombosIds(savedProduct.getId());
        assertEquals(0, retrievedCombosIds.size());
    }

    private void deleteAnExistingPurchasable(long purchasableId) {
        purchasableService.deletePurchasable(purchasableId);
        assertThrows(PurchasableNotFoundException.class, () -> purchasableService.getPurchasableById(purchasableId));
    }

    private PurchasableDTO findPurchasableInDatabaseByItsId(Purchasable purchasable) {
        long purchasableId = purchasable.getId();
        Optional<PurchasableDTO> found = purchasableService.getPurchasableById(purchasableId);

        assertTrue(found.isPresent());
        return found.get();
    }

    private static void assertPurchasableIsEqualToAPurchasableDTO(Purchasable purchasable, PurchasableDTO purchasableDTO) {
        assertEquals(purchasable.getName(), purchasableDTO.name());
        assertEquals(purchasable.getCategory(), purchasableDTO.category());
        assertEquals(purchasable.getDescription(), purchasableDTO.description());
        assertEquals(purchasable.getPrice(), purchasableDTO.price());
    }
}
