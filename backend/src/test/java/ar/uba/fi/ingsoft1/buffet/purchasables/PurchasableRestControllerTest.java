package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.closeTo;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PurchasableRestController.class)
@Import({SecurityConfig.class})
public class PurchasableRestControllerTest {

    private static final String TEST_NAME = "name";
    private static final String TEST_DESCRIPTION = "description";
    private static final String TEST_CATEGORY = "category";
    private static final float TEST_PRICE_MULTIPLIER = 0.5f;
    private static final String TEST_PHOTO_URL = "url";
    private static final String NOT_FOUND_ERR_MSG = "Purchasable not found";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PurchasableService purchasableService;

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetOnePurchasableByIdSuccessfully() throws Exception {
        final long id = 1;
        var dto = createPurchasablesDTO((int) id).getFirst();

        when(purchasableService.getPurchasableById(id)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/purchasables/" + id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results").isArray())
                .andExpect(jsonPath("$.results[0].id").value(id))
                .andExpect(jsonPath("$.results[0].name").value(TEST_NAME + id))
                .andExpect(jsonPath("$.results[0].description").value(TEST_DESCRIPTION + id))
                .andExpect(jsonPath("$.results[0].category").value(TEST_CATEGORY + id))
                .andExpect(jsonPath("$.results[0].price").value(TEST_PRICE_MULTIPLIER * id))
                .andExpect(jsonPath("$.results[0].available").value(0));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetPurchasableByIdThatDoesNotExistShouldBeNotFound() throws Exception {
        final long nonexistentId = 1L;

        mockMvc.perform(get("/purchasables/" + nonexistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The requested resource was not found."));
    }

    @Test
    void testGetAllPurchasables() throws Exception {
        final int amount = 10;
        var dtos = createPurchasablesDTO(amount);

        mockGetPurchasables(dtos);

        ResultActions result = mockMvc.perform(get("/purchasables")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results").isArray());

        for (int i = 0 ; i < amount ; i++) {
            String root = "$.results["+i+"]";
            result
                    .andExpect(jsonPath(root + ".id").value(i+1))
                    .andExpect(jsonPath(root + ".name").value(TEST_NAME + (i+1)))
                    .andExpect(jsonPath(root + ".description").value(TEST_DESCRIPTION + (i+1)))
                    .andExpect(jsonPath(root + ".category").value(TEST_CATEGORY + (i+1)))
                    .andExpect(jsonPath(root + ".price").value(closeTo(TEST_PRICE_MULTIPLIER * (i + 1), 0.001)))
                    .andExpect(jsonPath(root + ".available").value(i % 2));
        }
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanPostANewProduct() throws Exception {
        final long id = 1L;
        mockCreateProduct(id, 1);

        String body = generatePostProductBody();

        mockMvc.perform(post("/purchasables/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Product created successfully."))
                .andExpect(header().string("Location", "/purchasables/" + id));
    }

    @Test
    @WithMockUser
    void testStudentCannotPostANewProduct() throws Exception {
        final long id = 1L;
        mockCreateCombo(id, 1);

        String body = generatePostProductBody();

        mockMvc.perform(post("/purchasables/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanPostANewCombo() throws Exception {
        final long id = 1L;
        mockCreateCombo(id, 1);

        String body = generatePostComboBody();

        mockMvc.perform(post("/purchasables/combos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Combo created successfully."))
                .andExpect(header().string("Location", "/purchasables/" + id));
    }

    @Test
    @WithMockUser
    void testStudentCannotPostANewCombo() throws Exception {
        final long id = 1L;
        mockCreateCombo(id, 1);

        String body = generatePostComboBody();

        mockMvc.perform(post("/purchasables/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testPostedPurchasableCanBeFoundInTheGivenLocation() throws Exception {
        final long id = 1L;
        int availableQuantity = 0;
        PurchasableDTO dto = mockCreateProduct(id, availableQuantity);
        when(purchasableService.getPurchasableById(id)).thenReturn(Optional.of(dto));

        String body = generatePostProductBody();

        mockMvc.perform(post("/purchasables/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated());

        String root = "$.results[0]";
        mockMvc.perform(get("/purchasables/" + id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath(root + ".id").value(id))
                .andExpect(jsonPath(root + ".name").value(TEST_NAME))
                .andExpect(jsonPath(root + ".description").value(TEST_DESCRIPTION))
                .andExpect(jsonPath(root + ".category").value(TEST_CATEGORY))
                .andExpect(jsonPath(root + ".price").value(TEST_PRICE_MULTIPLIER))
                .andExpect(jsonPath(root + ".available").value(availableQuantity));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testPostPurchasableBadRequest() throws Exception {
        final long id = 12;
        mockCreateCombo(id, 1);

        String body = generateCommonBody(); // misses products

        mockMvc.perform(post("/purchasables/combos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanUpdateProductPrice() throws Exception {
        final long id = 1L;
        final int availableQuantity = 3;
        final float newPrice = TEST_PRICE_MULTIPLIER * 10;

        mockCreateProduct(id, availableQuantity);
        mockUpdateProduct(id, newPrice, availableQuantity);

        String updateBody = "{\"newPrice\": %.2f}".formatted(newPrice);

        mockMvc.perform(patch("/purchasables/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Price updated successfully"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testCannotUpdatePriceIfSmallerThanZero() throws Exception {
        final long id = 2L;
        final int availableQuantity = 3;
        final float newPrice = -TEST_PRICE_MULTIPLIER;

        mockCreateProduct(id, availableQuantity);

        String body = generatePostProductBody();
        mockMvc.perform(post("/purchasables/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        when(purchasableService.updatePurchasable(id, new PurchasableUpdateDTO(Optional.of(newPrice))))
                .thenThrow(new IllegalArgumentException("El precio no puede ser negativo"));

        String updateBody = "{\"newPrice\": %.2f}".formatted(newPrice);

        mockMvc.perform(patch("/purchasables/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Price must be equal or greater than zero."));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testUpdateProductThatDoesntExistFails() throws Exception {
        final long id = 1L;
        final float newPrice = TEST_PRICE_MULTIPLIER*10;

        String updateBody = "{\"newPrice\": %.2f}".formatted(newPrice);

        mockMvc.perform(patch("/purchasables/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(NOT_FOUND_ERR_MSG));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanDeleteProduct() throws Exception {
        final long id = 1L;
        final int availableQuantity = 3;

        mockCreateProduct(id, availableQuantity);

        mockMvc.perform(delete("/purchasables/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Purchasable deleted successfully"));
    }

    @Test
    @WithMockUser
    void testStudentCannotDeleteProduct() throws Exception {
        final long id = 1L;
        final int availableQuantity = 3;

        mockCreateProduct(id, availableQuantity);

        mockMvc.perform(delete("/purchasables/" + id))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteProductThatDoesntExistFails() throws Exception {
        final long id = 1L;

        doThrow(PurchasableNotFoundException.class).when(purchasableService).deletePurchasable(id);

        mockMvc.perform(delete("/purchasables/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The requested resource was not found."));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteProductUsedInComboFails() throws Exception {
        long idCombo = 1L;
        long idProduct = 2L;

        when(purchasableService.getProductDependentCombosIds(idProduct)).thenReturn(List.of(idCombo));
        doThrow(new PurchasableInUseException()).when(purchasableService).deletePurchasable(idProduct);

        mockMvc.perform(delete("/purchasables/" + idProduct))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot delete Product because it is used in Combos"));
    }

    private String generatePostProductBody() {
        return generateCommonBody() + """
            "ingredients": [
                {
                    "ingredientId": %d,
                    "neededAmount": %d
                },
                {
                    "ingredientId": %d,
                    "neededAmount": %d
                }
            ]
        }
        """.formatted(2, 10, 3, 5);
    }

    private String generatePostComboBody() {
        return generateCommonBody() + """
            "products": [
                {
                    "productId": %d,
                    "neededAmount": %d
                },
                {
                    "productId": %d,
                    "neededAmount": %d
                }
            ]
        }
        """.formatted(2, 10, 3, 5);
    }

    private String generateCommonBody() {
        return """
        {
            "name": "%s",
            "description": "%s",
            "category": "%s",
            "price": %.2f,
            "photoUrl": "%s",""".formatted(TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, TEST_PRICE_MULTIPLIER, TEST_PHOTO_URL);
    }

    private void mockGetPurchasables(List<PurchasableDTO> dtos) {
        when(purchasableService.getPurchasables()).thenReturn(dtos);
    }

    private PurchasableDTO mockCreateProduct(long id, Integer is_available) {
        PurchasableDTO dto = new PurchasableDTO(id, TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, TEST_PRICE_MULTIPLIER, TEST_PHOTO_URL, is_available);

        when(purchasableService.createPurchasable(new ProductCreateDTO(TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, TEST_PRICE_MULTIPLIER, TEST_PHOTO_URL, Map.of(2L, 10, 3L, 5))))
                .thenReturn(dto);

        return dto;
    }

    private PurchasableDTO mockUpdateProduct (long id, float newPrice, int availableQuantity) {
        PurchasableDTO dto = new PurchasableDTO(id, TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, newPrice, TEST_PHOTO_URL, availableQuantity);
        
        when(purchasableService.updatePurchasable(id, new PurchasableUpdateDTO(Optional.of(newPrice)))).thenReturn(Optional.of(dto));

        return dto;
    }

    private void mockCreateCombo(long id, int availableQuantity) {
        when(purchasableService.createPurchasable(new ComboCreateDTO(TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, TEST_PRICE_MULTIPLIER, TEST_PHOTO_URL, Map.of(2L, 10, 3L, 5))))
                .thenReturn(new PurchasableDTO(id, TEST_NAME, TEST_DESCRIPTION, TEST_CATEGORY, TEST_PRICE_MULTIPLIER, TEST_PHOTO_URL, availableQuantity));
    }

    private List<PurchasableDTO> createPurchasablesDTO(int amount) {
        List<PurchasableDTO> dtos = new ArrayList<>();

        for (int i = 1 ; i <= amount ; i++) {
            final String name = "name" + i;
            final String description = "description" + i;
            final String category = "category" + i;
            final float price = i * 0.5f;
            final String url = "url" + i;
            final int available = (i+1) % 2;
            dtos.add(new PurchasableDTO((long) i, name, description, category, price, url, available));
        }

        return dtos;
    }
}
