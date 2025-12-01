package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.category.CategoryDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.purchasable.PurchasableDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.purchasable.BuyPurchasableConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day.DayConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.payment.PaymentMethodConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.spends.total.SpendsTotalPriceConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.mail.UserMailConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.user.role.UserRoleConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time.TimeConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.*;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PromoRestController.class)
@Import({SecurityConfig.class})
public class PromoRestControllerTest {

    private static final String ADMIN_USERNAME = "admin";
    private static final String USER_USERNAME = "user";

    private static final Long PROMO_ID = 1L;
    private static final Long ACTIVE_PROMO_ID = 2L;
    private static final Long INACTIVE_PROMO_ID = 3L;
    private static final Long NONEXISTENT_PROMO_ID = 99L;

    private static final String PROMO_NAME = "promo_name";
    private static final String ACTIVE_PROMO_NAME = "active_promo_name";
    private static final String INACTIVE_PROMO_NAME = "inactive_promo_name";
    private static final String PROMO_DESCRIPTION = "promo_description";

    private static final Long PURCHASABLE_ID = 33L;
    private static final String PURCHASABLE_NAME = "purchasable_name";
    private static final String PURCHASABLE_DESCRIPTION = "purchasable_description";
    private static final String PURCHASABLE_CATEGORY = "purchasable_category";
    private static final Float PURCHASABLE_PRICE = 1000F;
    private static final String PURCHASABLE_PHOTO_URL = "purchasable_photo_url";
    private static final Integer PURCHASABLE_AVAILABLE = 1;

    private static final Integer TEST_AMOUNT = 2;
    private static final Float TEST_TOTAL = 1000F;
    private static final Float NEW_TOTAL = 900F;
    private static final String PAYMENT_METHOD = "CASH";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    private OrderCreateDTO makeOrderCreateDTO() {
        PurchasableItem item = new PurchasableItem(PURCHASABLE_ID, PURCHASABLE_NAME, TEST_AMOUNT);
        return new OrderCreateDTO(List.of(item), TEST_TOTAL, PAYMENT_METHOD);
    }

    private PromoCreateDTO makePromoCreateDTO(List<ConditionDTO> conditions, List<ActionDTO> actions) {
        return new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);
    }

    private PromoApplyDTO makePromoApplyDTO() {
        return new PromoApplyDTO(makeOrderCreateDTO(), List.of(PROMO_ID, PROMO_ID + 1));
    }

    private PromosAppliedResultDTO makePromosAppliedResultDTO() {
        PurchasableDTO purchasableDTO = new PurchasableDTO(PURCHASABLE_ID, PURCHASABLE_NAME, PURCHASABLE_DESCRIPTION, PURCHASABLE_CATEGORY, PURCHASABLE_PRICE, PURCHASABLE_PHOTO_URL, PURCHASABLE_AVAILABLE);

        OrderItemComparisonDTO orderItemComparisonDTO = new OrderItemComparisonDTO(purchasableDTO, TEST_AMOUNT, TEST_AMOUNT, NEW_TOTAL, TEST_TOTAL);
        OrderCreateDTO newOrder = new OrderCreateDTO(List.of(new PurchasableItem(PURCHASABLE_ID, PURCHASABLE_NAME, TEST_AMOUNT)), NEW_TOTAL, PAYMENT_METHOD);
        OrderComparisonDTO orderComp = new OrderComparisonDTO(newOrder, NEW_TOTAL, TEST_TOTAL, List.of(orderItemComparisonDTO));

        return new PromosAppliedResultDTO(orderComp, List.of());
    }

    private ConditionDTO createBuyCategoryCondition() {
        return new BuyCategoryConditionDTO();
    }

    private ConditionDTO createBuyPurchasableCondition() {
        return new BuyPurchasableConditionDTO();
    }

    private ConditionDTO createDayCondition() {
        return new DayConditionDTO();
    }

    private ConditionDTO createPaymentMethodCondition() {
        return new PaymentMethodConditionDTO();
    }

    private ConditionDTO createSpendsTotalPriceCondition() {
        return new SpendsTotalPriceConditionDTO();
    }

    private ConditionDTO createUserMailCondition() {
        return new UserMailConditionDTO();
    }

    private ConditionDTO createUserRoleCondition() {
        return new UserRoleConditionDTO();
    }

    private ConditionDTO createTimeCondition() {
        return new TimeConditionDTO();
    }

    private ActionDTO createAddPurchasableAction() {
        return new AddPurchasableActionDTO();
    }

    private ActionDTO createCategoryDiscountAction() {
        return new CategoryDiscountActionDTO();
    }

    private ActionDTO createPurchasableDiscountAction() {
        return new PurchasableDiscountActionDTO();
    }

    private ActionDTO createTotalDiscountAction() {
        return new TotalDiscountActionDTO();
    }

    private List<ConditionDTO> makeConditions() {
        return List.of(createSpendsTotalPriceCondition(), createPaymentMethodCondition(), createDayCondition(), createTimeCondition());
    }

    private List<ActionDTO> makeActions() {
        return List.of(createTotalDiscountAction(), createAddPurchasableAction());
    }

    private Promo createActivePromo(Long id) {
        Promo promo = new Promo(ACTIVE_PROMO_NAME, PROMO_DESCRIPTION);
        promo.setId(id);
        return promo;
    }

    private Promo createInactivePromo(Long id) {
        Promo promo = createActivePromo(id);
        promo.setName(INACTIVE_PROMO_NAME);
        promo.switchActive();
        return promo;
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoAsAdminReturnsCreated() throws Exception {
        PromoCreateDTO dto = makePromoCreateDTO(List.of(createBuyCategoryCondition()), List.of(createCategoryDiscountAction()));

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Promo created successfully"));
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.USER_ROLE})
    public void testCreatePromoAsUserReturnsForbidden() throws Exception {
        PromoCreateDTO dto = makePromoCreateDTO(List.of(createBuyPurchasableCondition()), List.of(createPurchasableDiscountAction()));

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        verify(promoService, never()).createPromo(any());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoNullConditionsReturnsBadRequest() throws Exception {
        PromoCreateDTO dto = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, null, makeActions());

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action"))
                .when(promoService).createPromo(any());

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoEmptyConditionsReturnsBadRequest() throws Exception {
        PromoCreateDTO dto = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, List.of(), makeActions());

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action"))
                .when(promoService).createPromo(any());

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoNullActionsReturnsBadRequest() throws Exception {
        PromoCreateDTO dto = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, List.of(createUserMailCondition()), null);

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action"))
                .when(promoService).createPromo(any());

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoEmptyActionsReturnsBadRequest() throws Exception {
        PromoCreateDTO dto = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, List.of(createUserRoleCondition()), List.of());

        doThrow(new IllegalArgumentException("A promo must have at leat one condition and one action"))
                .when(promoService).createPromo(any());

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testCreatePromoWithMixedTypesReturnsCreated() throws Exception {
        PromoCreateDTO dto = makePromoCreateDTO(makeConditions(), makeActions());

        mockMvc.perform(post("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testSwitchActivePromoAsAdminReturnsOk() throws Exception {
        mockMvc.perform(patch("/promos/{id}", PROMO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Promo updated successfully"));
    }

    @Test
    @WithMockUser()
    public void testSwitchActivePromoAsUserReturnsForbidden() throws Exception {
        mockMvc.perform(patch("/promos/{id}", PROMO_ID))
                .andExpect(status().isForbidden());

        verify(promoService, never()).switchActivePromo(any(Long.class));
    }

    @Test
    @WithMockUser(roles = {SecurityConfig.ADMIN_ROLE})
    public void testSwitchActivePromoNonexistentIdReturnsNotFound() throws Exception {
        doThrow(new OpenApiResourceNotFoundException("Promo not found"))
                .when(promoService).switchActivePromo(NONEXISTENT_PROMO_ID);

        mockMvc.perform(patch("/promos/{id}", NONEXISTENT_PROMO_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetPublicPromosReturnsOnlyActivePromos() throws Exception {
        Promo promo = createActivePromo(ACTIVE_PROMO_ID);
        when(promoService.getPromos(null)).thenReturn(List.of(new PromoShowDTO(promo)));

        mockMvc.perform(get("/promos"))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.results[0].id").value(promo.getId()))
                .andExpect(jsonPath("$.results[0].name").value(promo.getName()))
                .andExpect(jsonPath("$.results[0].description").value(promo.getDescription()))
                .andExpect(jsonPath("$.results[0].active").value(promo.isActive()));
    }

    @Test
    public void testGetAdminPromosAsAdminReturnsAllPromos() throws Exception {
        jwtSetUpUser(ADMIN_USERNAME, SecurityConfig.ADMIN_ROLE);

        Promo active = createActivePromo(ACTIVE_PROMO_ID);
        Promo inactive = createInactivePromo(INACTIVE_PROMO_ID);

        when(promoService.getPromos(ADMIN_USERNAME))
                .thenReturn(List.of(new PromoShowDTO(active), new PromoShowDTO(inactive)));

        mockMvc.perform(get("/promos/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))

                .andExpect(jsonPath("$.results[0].id").value(active.getId()))
                .andExpect(jsonPath("$.results[0].name").value(active.getName()))
                .andExpect(jsonPath("$.results[0].description").value(active.getDescription()))
                .andExpect(jsonPath("$.results[0].active").value(active.isActive()))

                .andExpect(jsonPath("$.results[1].id").value(inactive.getId()))
                .andExpect(jsonPath("$.results[1].name").value(inactive.getName()))
                .andExpect(jsonPath("$.results[1].description").value(inactive.getDescription()))
                .andExpect(jsonPath("$.results[1].active").value(inactive.isActive()));
    }

    @Test
    @WithMockUser
    public void testGetAdminPromosAsUserReturnsForbidden() throws Exception {
        mockMvc.perform(get("/promos/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetApplicablePromosAsUserReturnsPromoList() throws Exception {
        jwtSetUpUser(USER_USERNAME, SecurityConfig.USER_ROLE);

        Promo promoA = createActivePromo(ACTIVE_PROMO_ID);
        Promo promoB = createActivePromo(ACTIVE_PROMO_ID + 1);

        when(promoService.getApplicablePromos(any(OrderCreateDTO.class), eq(USER_USERNAME)))
                .thenReturn(List.of(new PromoShowDTO(promoA), new PromoShowDTO(promoB)));

        mockMvc.perform(post("/promos/applicables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(makeOrderCreateDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))

                .andExpect(jsonPath("$.results[0].id").value(promoA.getId()))
                .andExpect(jsonPath("$.results[0].name").value(promoA.getName()))
                .andExpect(jsonPath("$.results[0].description").value(promoA.getDescription()))
                .andExpect(jsonPath("$.results[0].active").value(promoA.isActive()))

                .andExpect(jsonPath("$.results[1].id").value(promoB.getId()))
                .andExpect(jsonPath("$.results[1].name").value(promoB.getName()))
                .andExpect(jsonPath("$.results[1].description").value(promoB.getDescription()))
                .andExpect(jsonPath("$.results[1].active").value(promoB.isActive()));
    }

    @Test
    public void testGetApplicablePromosNotLoggedInReturnsForbidden() throws Exception {
        mockMvc.perform(post("/promos/applicables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(makeOrderCreateDTO())))
                .andExpect(status().isForbidden());

        verify(promoService, never()).getApplicablePromos(any(OrderCreateDTO.class), any(String.class));
    }

    @Test
    public void testApplyPromoAsUserReturnsComparisonDTO() throws Exception {
        jwtSetUpUser(USER_USERNAME, SecurityConfig.USER_ROLE);

        when(promoService.applyPromos(any(PromoApplyDTO.class), eq(USER_USERNAME)))
                .thenReturn(makePromosAppliedResultDTO());

        mockMvc.perform(put("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(makePromoApplyDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))

                .andExpect(jsonPath("$.results.order.newOrder.paymentMethod").value(PAYMENT_METHOD))

                .andExpect(jsonPath("$.results.order.newTotal").value(NEW_TOTAL))
                .andExpect(jsonPath("$.results.order.oldTotal").value(TEST_TOTAL))

                .andExpect(jsonPath("$.results.order.items").isArray())
                .andExpect(jsonPath("$.results.order.items[0].purchasableDTO.name").value(PURCHASABLE_NAME))
                .andExpect(jsonPath("$.results.order.items[0].currentAmount").value(TEST_AMOUNT))
                .andExpect(jsonPath("$.results.order.items[0].originalAmount").value(TEST_AMOUNT))
                .andExpect(jsonPath("$.results.order.items[0].currentTotalPrice").value(NEW_TOTAL))
                .andExpect(jsonPath("$.results.order.items[0].originalTotalPrice").value(TEST_TOTAL))

                .andExpect(jsonPath("$.results.promosNotApplied").isEmpty());
    }

    @Test
    public void testApplyPromoNotLoggedInReturnsForbidden() throws Exception {
        mockMvc.perform(put("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(makePromoApplyDTO())))
                .andExpect(status().isForbidden());

        verify(promoService, never()).applyPromos(any(PromoApplyDTO.class), any(String.class));
    }

    @Test
    public void testApplyPromoServiceThrowsNotFoundReturnsNotFound() throws Exception {
        jwtSetUpUser(USER_USERNAME, SecurityConfig.USER_ROLE);

        doThrow(new OpenApiResourceNotFoundException("Invalid Username for order"))
                .when(promoService).applyPromos(any(PromoApplyDTO.class), any(String.class));

        mockMvc.perform(put("/promos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(makePromoApplyDTO())))
                .andExpect(status().isNotFound());
    }
}
