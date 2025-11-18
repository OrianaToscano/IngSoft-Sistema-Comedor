package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PromoRestController.class)
@Import({SecurityConfig.class})
public class PromoRestControllerTest {

    private static final Long NONEXISTENT_PROMO_ID = 99L;

    private static final Long PROMO_ID = 1L;
    private static final String PROMO_NAME = "promo_name";
    private static final String PROMO_DESCRIPTION = "promo_description";

    private static final String BUY_CATEGORY = "BUY_CATEGORY";
    private static final String TEST_CATEGORY = "category";
    private static final String TEST_OPERATOR = "AT_LEAST";
    private static final Integer TEST_AMOUNT = 2;

    private static final String ADD_PURCHASABLE = "ADD_PURCHASABLE";
    private static final String DISCOUNT_TYPE = "PERCENTAGE";
    private static final Integer DISCOUNT_VALUE = 100;

    private static final Long PURCHASABLE_ID = 33L;
    private static final String PURCHASABLE_NAME = "purchasable_name";

    private static final Float TEST_TOTAL = 1000F;
    private static final String PAYMENT_METHOD = "CASH";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PromoService promoService;

    @MockitoBean
    private JwtService jwtService;

    private void jwtSetUpUser(String username, String role) {
        JwtUserDetails principal = Mockito.mock(JwtUserDetails.class);

        when(principal.username()).thenReturn(username);

        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, List.of(new SimpleGrantedAuthority("ROLE_%s".formatted(role))));

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private List<ConditionDTO> createSimpleCondition() {
        return List.of(new BuyCategoryConditionDTO());
    }

    private List<ActionDTO> createSimpleAction() {
        return List.of(new AddPurchasableActionDTO());
    }

    private PromoCreateDTO createPromoCreateDTO(List<ConditionDTO> conditions, List<ActionDTO> actions) {
        return new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);
    }

    private String generateOrderCreateDTOBody() {
        String purchasableItem = """
                {
                    "id": %d,
                    "name": "%s",
                    "amount": %d
                }
                """.formatted(PURCHASABLE_ID, PURCHASABLE_NAME, TEST_AMOUNT);

        return """
                {
                    "purchasables": [
                        %s
                    ],
                    "total": %f
                }
                """.formatted(purchasableItem, TEST_TOTAL);
    }

    private String generatePromoApplyDTOBody() {
        return """
                {
                    "order": %s,
                    "paymentMethod": "%s",
                    "promoIds": [ %s ]
                }
                """.formatted(generateOrderCreateDTOBody(), PAYMENT_METHOD, "1, 2");
    }

    private String generateCommonBody() {
        return """
                {
                    "name": "%s",
                    "description": "%s",
                """.formatted(PROMO_NAME, PROMO_DESCRIPTION);
    }

    private String generateBuyCategoryConditionJSON() {
        return """
                {
                            "type": "%s",
                            "category": "%s",
                            "operator": "%s",
                            "amount": %d,
                            "spends": null
                        }""".formatted(BUY_CATEGORY, TEST_CATEGORY, TEST_OPERATOR, TEST_AMOUNT);
    }

    private String generateAddPurchasableActionJSON() {
        return """
                {
                            "type": "%s",
                            "purchasableId": "%s",
                            "amount": %d,
                            "discountType": "%s",
                            "discountValue": %d
                        }""".formatted(ADD_PURCHASABLE, PURCHASABLE_ID, TEST_AMOUNT, DISCOUNT_TYPE, DISCOUNT_VALUE);
    }

    private String generatePostPromoBody(String conditionsJSON, String actionsJSON) {
        return generateCommonBody() + """
                    "conditions": %s,
                    "actions": %s
                }
                """.formatted(conditionsJSON, actionsJSON);
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoAsAdminReturnsCreated() throws Exception {
        String conditionJSON = generateBuyCategoryConditionJSON();
        conditionJSON = "[ %s ]".formatted(conditionJSON);

        String actionJSON = generateAddPurchasableActionJSON();
        actionJSON = "[ %s ]".formatted(actionJSON);

        String body = generatePostPromoBody(conditionJSON, actionJSON);

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("Promo created successfully"));
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.USER_ROLE})
    public void testCreatePromoAsUserReturnsForbidden() throws Exception {
        String conditionJSON = generateBuyCategoryConditionJSON();
        conditionJSON = "[ %s ]".formatted(conditionJSON);

        String actionJSON = generateAddPurchasableActionJSON();
        actionJSON = "[ %s ]".formatted(actionJSON);

        String body = generatePostPromoBody(conditionJSON, actionJSON);

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());

        verify(promoService, never()).createPromo(any(PromoCreateDTO.class));
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoNullConditionsReturnsBadRequest() throws Exception {
        String actionJSON = generateAddPurchasableActionJSON();
        actionJSON = "[ %s ]".formatted(actionJSON);

        String body = generatePostPromoBody("null", actionJSON);

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action")).when(promoService).createPromo(any(PromoCreateDTO.class));

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoEmptyConditionsReturnsBadRequest() throws Exception {
        String actionJSON = generateAddPurchasableActionJSON();
        actionJSON = "[ %s ]".formatted(actionJSON);

        String body = generatePostPromoBody("[]", actionJSON);

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action")).when(promoService).createPromo(any(PromoCreateDTO.class));

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoNullActionsReturnsBadRequest() throws Exception {
        String conditionJSON = generateBuyCategoryConditionJSON();
        conditionJSON = "[ %s ]".formatted(conditionJSON);

        String body = generatePostPromoBody(conditionJSON, "null");

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action")).when(promoService).createPromo(any(PromoCreateDTO.class));

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoEmptyActionsReturnsBadRequest() throws Exception {
        String conditionJSON = generateBuyCategoryConditionJSON();
        conditionJSON = "[ %s ]".formatted(conditionJSON);

        String body = generatePostPromoBody(conditionJSON, "[]");

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action")).when(promoService).createPromo(any(PromoCreateDTO.class));

        mockMvc.perform(post("/promos").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testSwitchActivePromoAsAdminReturnsOk() throws Exception {
        mockMvc.perform(patch("/promos/%s".formatted(PROMO_ID))).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.message").value("Promo updated successfully"));
    }

    @Test
    @WithMockUser()
    public void testSwitchActivePromoAsUserReturnsForbidden() throws Exception {
        mockMvc.perform(patch("/promos/%s".formatted(PROMO_ID))).andExpect(status().isForbidden());

        verify(promoService, never()).switchActivePromo(any());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testSwitchActivePromoNonexistentIdReturnsNotFound() throws Exception {
        doThrow(new OpenApiResourceNotFoundException("Promo not found")).when(promoService).switchActivePromo(NONEXISTENT_PROMO_ID);

        mockMvc.perform(patch("/promos/%s".formatted(NONEXISTENT_PROMO_ID))).andExpect(status().isNotFound());
    }
}
