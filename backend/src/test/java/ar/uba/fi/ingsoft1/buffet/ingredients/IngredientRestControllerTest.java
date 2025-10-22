package ar.uba.fi.ingsoft1.buffet.ingredients;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientCreateDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientDTO;
import ar.uba.fi.ingsoft1.buffet.ingredients.dtos.IngredientUpdateDTO;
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
import java.util.Optional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = IngredientRestController.class)
@Import({SecurityConfig.class})
public class IngredientRestControllerTest {

    private static final String TEST_NAME = "name";
    private static final int TEST_STOCK = 5;
    private static final String TEST_UNIT = "g";
    private static final int TEST_MINIMUM_STOCK = 10;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private IngredientService ingredientService;

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetOneIngredientByIdSuccessfully() throws Exception{
        final long id = 1;
        var dto = createIngredientsDTO((int) id).getFirst();

        when(ingredientService.getIngredientById(id)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/ingredients/" + id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results").isArray())
                .andExpect(jsonPath("$.results[0].id").value(id))
                .andExpect(jsonPath("$.results[0].name").value(TEST_NAME + id))
                .andExpect(jsonPath("$.results[0].stock").value(TEST_STOCK))
                .andExpect(jsonPath("$.results[0].unit").value(TEST_UNIT))
                .andExpect(jsonPath("$.results[0].minimumStock").value(TEST_MINIMUM_STOCK));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetOneIngredientByIdWithInvalidParametersFails() throws Exception{
        final long id = 1;
        var dto = createIngredientsDTO((int) id).getFirst();

        when(ingredientService.getIngredientById(id)).thenReturn(Optional.of(dto));
        String parameter = "extra_parameter";

        mockMvc.perform(get("/ingredients/" + id)
                        .param(parameter, TEST_NAME + id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The parameters are invalid."))
                .andExpect(jsonPath("$.invalidParameters").isArray())
                .andExpect(jsonPath("$.invalidParameters[0]").value(parameter));
    }


    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanGetAllIngredients() throws Exception {
        final int amount = 10;
        var dtos = createIngredientsDTO(amount);

        mockGetIngredients(dtos);

        ResultActions result = mockMvc.perform(get("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results").isArray());

        for (int i = 0 ; i < amount ; i++) {
            String root = "$.results["+i+"]";
            result
                    .andExpect(jsonPath(root + ".id").value(i+1))
                    .andExpect(jsonPath(root + ".name").value(TEST_NAME + i+1))
                    .andExpect(jsonPath(root + ".stock").value(TEST_STOCK))
                    .andExpect(jsonPath(root + ".unit").value(TEST_UNIT))
                    .andExpect(jsonPath(root + ".minimumStock").value(TEST_MINIMUM_STOCK));
        }
    }

    @Test
    @WithMockUser(roles = {"EMPLOYEE"})
    void testEmployeeCanGetAllIngredients() throws Exception {
        testAdminCanGetAllIngredients();
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testUserCannotGetAllIngredients() throws Exception {
        final int amount = 10;
        var dtos = createIngredientsDTO(amount);

        mockGetIngredients(dtos);

        mockMvc.perform(get("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.results").value("Access is denied"));

    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanPostANewProduct() throws Exception {
        final long id = 1L;
        mockCreateIngredient(id);

        String body = generatePostIngredientBody();

        mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Ingredient created successfully."));
    }

    @Test
    @WithMockUser(roles = {"EMPLOYEE"})
    void testEmployeeCannotPostANewProduct() throws Exception {
        final long id = 1L;
        mockCreateIngredient(id);

        String body = generatePostIngredientBody();

        mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Access is denied"));

    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanUpdateStockSuccessfully() throws Exception {
        final long id = 1L;
        final Integer addedStock = 10;

        mockCreateIngredient(id);
        IngredientDTO updatedDto = mockUpdateIngredient(id, addedStock);

        String updateBody = "{\"stock\": %d}".formatted(addedStock);

        mockMvc.perform(patch("/ingredients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Stock updated successfully"));

        mockGetIngredients(List.of(updatedDto));

        mockMvc.perform(get("/ingredients/" + id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.results.stock").value(TEST_STOCK+addedStock));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testCannotUpdateStockIfSmallerThanZero() throws Exception {
        final long id = 1L;
        final Integer addedStock = -10;

        mockCreateIngredient(id);
        mockUpdateIngredient(id, addedStock);

        String updateBody = "{\"stock\": %d}".formatted(addedStock);

        mockMvc.perform(patch("/ingredients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Stock must be equal or greater than zero."));

    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testUpdateProductThatDoesntExistFails() throws Exception {
        final long id = 1L;
        final Integer addedStock = 10;

        String updateBody = "{\"stock\": %d}".formatted(addedStock);

        mockMvc.perform(patch("/ingredients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The requested resource was not found."));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanDeleteIngredient() throws Exception {
        final long id = 1;

        mockCreateIngredient(id);

        mockMvc.perform(delete("/ingredients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Ingredient deleted successfully."));

    }

    @Test
    @WithMockUser
    void testStudentCannotDeleteIngredient() throws Exception {
        final long id = 1L;

        mockCreateIngredient(id);

        mockMvc.perform(delete("/ingredients/" + id))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteIngredientThatDoesntExistFails() throws Exception {
        final long id = 1L;

        mockMvc.perform(delete("/ingredients/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The requested resource was not found."));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteIngredientUsedInProductFails() throws Exception {
        final long idIngredient = 1L;
        final long idProduct = 2L;

        mockCreateIngredient(idIngredient);

        when(ingredientService.getIngredientDependentProductsIds(idProduct)).thenReturn(List.of(idIngredient));

        mockMvc.perform(delete("/ingredients/" + idIngredient))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot delete Ingredient because it is used in Products."))
                .andExpect(jsonPath("$.dependentProductsIds").value(containsInAnyOrder(idProduct)));

    }

    private List<IngredientDTO> createIngredientsDTO(int amount) {
        List<IngredientDTO> dtos = new ArrayList<>();

        for (int i = 1 ; i <= amount ; i++) {
            dtos.add(new IngredientDTO(i, TEST_NAME+i, TEST_STOCK, TEST_UNIT, TEST_MINIMUM_STOCK));
        }

        return dtos;
    }

    private String generatePostIngredientBody() {
        return """
        {
            "name": "%s",
            "stock": %d,
            "unit": "%s",
            "minimumStock": %d
        }""".formatted(TEST_NAME, TEST_STOCK, TEST_UNIT, TEST_MINIMUM_STOCK);
    }




    private void mockGetIngredients(List<IngredientDTO> dtos) {
        when(ingredientService.getIngredients()).thenReturn(dtos);
    }

    private IngredientDTO mockCreateIngredient(long id) {
        IngredientDTO dto = new IngredientDTO(id, TEST_NAME, TEST_STOCK, TEST_UNIT, TEST_MINIMUM_STOCK);

        when(ingredientService.createIngredient(new IngredientCreateDTO(TEST_NAME, TEST_STOCK, TEST_UNIT, TEST_MINIMUM_STOCK)))
                .thenReturn(dto);

        return dto;
    }

    private IngredientDTO mockUpdateIngredient (long id, Integer addedStock) {
        IngredientDTO dto = new IngredientDTO(id, TEST_NAME, TEST_STOCK, TEST_UNIT, addedStock);

        when(ingredientService.updateIngredient(id, new IngredientUpdateDTO(Optional.of(addedStock)))).thenReturn(Optional.of(dto));

        return dto;
    }

}
