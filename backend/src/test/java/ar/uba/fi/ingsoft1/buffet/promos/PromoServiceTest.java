package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day.DayConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoApplyDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoShowDTO;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ActionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ConditionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.OrderPreviewFactory;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springdoc.api.OpenApiResourceNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PromoServiceTest {

    private static final String ADMIN_USERNAME = "admin_username";
    private static final String USER_USERNAME = "user_username";
    private static final String NONEXISTENT_USERNAME = "nonexistent_username";

    private static final Long PROMO_ID = 1L;
    private static final String PROMO_NAME = "promo_name";
    private static final String PROMO_DESCRIPTION = "promo_description";

    private static final Long ACTIVE_PROMO_ID = 2L;
    private static final String ACTIVE_PROMO_NAME = "active_promo_name";

    private static final Long INACTIVE_PROMO_ID = 3L;
    private static final String INACTIVE_PROMO_NAME = "inactive_promo_name";

    private static final Long NONEXISTENT_PROMO_ID = 99L;

    private static final Long PURCHASABLE_ID = 33L;
    private static final String PURCHASABLE_NAME = "purchasable_name";
    private static final String PURCHASABLE_DESCRIPTION = "purchasable_description";
    private static final String PURCHASABLE_CATEGORY = "purchasable_category";
    private static final Integer PURCHASABLE_AVAILABLE = 100;
    private static final Integer PURCHASABLE_AMOUNT = 2;
    private static final Float PURCHASABLE_PRICE = 1000F;

    private static final Float TOTAL = 1000F;

    private static final String PAYMENT_METHOD = "CASH";

    @Mock
    private AuthValidator authValidator;

    @Mock
    private PromoRepository promoRepository;

    @Mock
    private ConditionFactory conditionFactory;

    @Mock
    private ActionFactory actionFactory;

    @Mock
    private OrderPreviewFactory orderPreviewFactory;

    @InjectMocks
    private PromoService promoService;

    private List<ConditionDTO> createSimpleCondition() {
        return List.of(new BuyCategoryConditionDTO());
    }

    private List<ConditionDTO> createMultipleConditions() {
        return List.of(new BuyCategoryConditionDTO(), new DayConditionDTO());
    }

    private Condition mockCondition(List<ConditionDTO> conditions) {
        Condition mockCondition = mock(Condition.class);
        when(conditionFactory.buildConditions(conditions)).thenReturn(mockCondition);
        return mockCondition;
    }

    private List<ActionDTO> createSimpleAction() {
        return List.of(new AddPurchasableActionDTO());
    }

    private List<ActionDTO> createMultipleActions() {
        return List.of(new AddPurchasableActionDTO(), new TotalDiscountActionDTO());
    }

    private Action mockAction(List<ActionDTO> actions) {
        Action mockAction = mock(Action.class);
        when(actionFactory.buildActions(actions)).thenReturn(mockAction);
        return mockAction;
    }

    private void mockUser(String username, String role) {
        when(authValidator.getRole(username)).thenReturn(role);
    }

    private void mockPromos() {
        Promo activePromo = new Promo(ACTIVE_PROMO_NAME, PROMO_DESCRIPTION);
        activePromo.setId(ACTIVE_PROMO_ID);
        Promo inactivePromo = new Promo(INACTIVE_PROMO_NAME, PROMO_DESCRIPTION);
        inactivePromo.setId(INACTIVE_PROMO_ID);
        inactivePromo.switchActive();

        List<Promo> allPromos = List.of(activePromo, inactivePromo);
        when(promoRepository.findAll()).thenReturn(allPromos);
    }

    private PurchasableItem createPurchasableItem() {
        return new PurchasableItem(PURCHASABLE_ID, PURCHASABLE_NAME, PURCHASABLE_AMOUNT);
    }

    private OrderCreateDTO createOrderCreateDTO() {
        PurchasableItem purchasableItem = createPurchasableItem();
        return new OrderCreateDTO(List.of(purchasableItem), TOTAL);
    }

    private PurchasableDTO createPurchasableDTO() {
        return new PurchasableDTO(PURCHASABLE_ID, PURCHASABLE_NAME, PURCHASABLE_DESCRIPTION, PURCHASABLE_CATEGORY, PURCHASABLE_PRICE, PURCHASABLE_AVAILABLE);
    }

    private Promo mockPromo(Long id, boolean active) {
        Promo promo = mock(Promo.class);
        when(promo.getId()).thenReturn(id);
        when(promo.getName()).thenReturn(PROMO_NAME);
        when(promo.getDescription()).thenReturn(PROMO_DESCRIPTION);
        when(promo.isActive()).thenReturn(active);

        return promo;
    }

    private PromoApplyDTO createPromoApplyDTO(OrderCreateDTO orderCreateDTO, List<Long> promoIds) {
        return new PromoApplyDTO(orderCreateDTO, PAYMENT_METHOD, promoIds);
    }

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreatePromoSimpleConditionSimpleAction() {
        List<ConditionDTO> conditions = createSimpleCondition();
        List<ActionDTO> actions = createSimpleAction();

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        Condition mockCondition = mockCondition(conditions);
        Action mockAction = mockAction(actions);

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.createPromo(promoCreateDTO);

        verify(promoRepository, times(1)).save(promoCaptor.capture());
        Promo savedPromo = promoCaptor.getValue();

        assertNotNull(savedPromo);
        assertEquals(PROMO_NAME, savedPromo.getName());
        assertEquals(PROMO_DESCRIPTION, savedPromo.getDescription());

        assertNotNull(savedPromo.getCondition());
        assertEquals(mockCondition, savedPromo.getCondition());

        assertNotNull(savedPromo.getAction());
        assertEquals(mockAction, savedPromo.getAction());
    }

    @Test
    public void testCreatePromoMultipleConditionsSimpleAction() {
        List<ConditionDTO> conditions = createMultipleConditions();
        List<ActionDTO> actions = createSimpleAction();

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        Condition mockCondition = mockCondition(conditions);
        Action mockAction = mockAction(actions);

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.createPromo(promoCreateDTO);

        verify(promoRepository, times(1)).save(promoCaptor.capture());
        Promo savedPromo = promoCaptor.getValue();

        assertNotNull(savedPromo);
        assertEquals(PROMO_NAME, savedPromo.getName());
        assertEquals(PROMO_DESCRIPTION, savedPromo.getDescription());

        assertNotNull(savedPromo.getCondition());
        assertEquals(mockCondition, savedPromo.getCondition());

        assertNotNull(savedPromo.getAction());
        assertEquals(mockAction, savedPromo.getAction());
    }

    @Test
    public void testCreatePromoSimpleConditionMultipleActions() {
        List<ConditionDTO> conditions = createSimpleCondition();
        List<ActionDTO> actions = createMultipleActions();

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        Condition mockCondition = mockCondition(conditions);
        Action mockAction = mockAction(actions);

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.createPromo(promoCreateDTO);

        verify(promoRepository, times(1)).save(promoCaptor.capture());
        Promo savedPromo = promoCaptor.getValue();

        assertNotNull(savedPromo);
        assertEquals(PROMO_NAME, savedPromo.getName());
        assertEquals(PROMO_DESCRIPTION, savedPromo.getDescription());

        assertNotNull(savedPromo.getCondition());
        assertEquals(mockCondition, savedPromo.getCondition());

        assertNotNull(savedPromo.getAction());
        assertEquals(mockAction, savedPromo.getAction());
    }

    @Test
    public void testCreatePromoMultipleConditionsMultipleActions() {
        List<ConditionDTO> conditions = createMultipleConditions();
        List<ActionDTO> actions = createMultipleActions();

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        Condition mockCondition = mockCondition(conditions);
        Action mockAction = mockAction(actions);

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.createPromo(promoCreateDTO);

        verify(promoRepository, times(1)).save(promoCaptor.capture());
        Promo savedPromo = promoCaptor.getValue();

        assertNotNull(savedPromo);
        assertEquals(PROMO_NAME, savedPromo.getName());
        assertEquals(PROMO_DESCRIPTION, savedPromo.getDescription());

        assertNotNull(savedPromo.getCondition());
        assertEquals(mockCondition, savedPromo.getCondition());

        assertNotNull(savedPromo.getAction());
        assertEquals(mockAction, savedPromo.getAction());
    }

    @Test
    public void testCreatePromoNullConditionsThrowsException() {
        ActionDTO actionDTO = new TotalDiscountActionDTO();
        List<ActionDTO> actions = List.of(actionDTO);

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, null, actions);

        assertThrows(IllegalArgumentException.class, () -> promoService.createPromo(promoCreateDTO));

        verify(promoRepository, never()).save(any(Promo.class));
    }

    @Test
    public void testCreatePromoEmptyConditionsThrowsException() {
        List<ConditionDTO> conditions = List.of();

        ActionDTO actionDTO = new TotalDiscountActionDTO();
        List<ActionDTO> actions = List.of(actionDTO);

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        assertThrows(IllegalArgumentException.class, () -> promoService.createPromo(promoCreateDTO));

        verify(promoRepository, never()).save(any(Promo.class));
    }

    @Test
    public void testCreatePromoNullActionsThrowsException() {
        ConditionDTO conditionDTO = new BuyCategoryConditionDTO();
        List<ConditionDTO> conditions = List.of(conditionDTO);

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, null);

        assertThrows(IllegalArgumentException.class, () -> promoService.createPromo(promoCreateDTO));

        verify(promoRepository, never()).save(any(Promo.class));
    }

    @Test
    public void testCreatePromoEmptyActionsThrowsException() {
        ConditionDTO conditionDTO = new BuyCategoryConditionDTO();
        List<ConditionDTO> conditions = List.of(conditionDTO);

        List<ActionDTO> actions = List.of();

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        assertThrows(IllegalArgumentException.class, () -> promoService.createPromo(promoCreateDTO));

        verify(promoRepository, never()).save(any(Promo.class));
    }

    @Test
    public void testGetPromosAsAdminReturnsAllPromos() {
        mockUser(ADMIN_USERNAME, SecurityConfig.ADMIN_ROLE);
        mockPromos();

        List<PromoShowDTO> result = promoService.getPromos(ADMIN_USERNAME);

        assertEquals(2, result.size());
        assertEquals(ACTIVE_PROMO_NAME, result.getFirst().name());
        assertEquals(ACTIVE_PROMO_ID, result.getFirst().id());
        assertTrue(result.getFirst().active());
        assertEquals(INACTIVE_PROMO_NAME, result.get(1).name());
        assertEquals(INACTIVE_PROMO_ID, result.get(1).id());
        assertFalse(result.get(1).active());
    }

    @Test
    public void testGetPromosAsUserReturnsOnlyActivePromos() {
        mockUser(USER_USERNAME, SecurityConfig.USER_ROLE);
        mockPromos();

        List<PromoShowDTO> result = promoService.getPromos(USER_USERNAME);

        assertEquals(1, result.size());
        assertEquals(ACTIVE_PROMO_NAME, result.getFirst().name());
        assertEquals(ACTIVE_PROMO_ID, result.getFirst().id());
        assertTrue(result.getFirst().active());
    }

    @Test
    public void testGetPromosWhenNoPromosReturnsEmptyList() {
        mockUser(ADMIN_USERNAME, SecurityConfig.ADMIN_ROLE);

        List<PromoShowDTO> result = promoService.getPromos(ADMIN_USERNAME);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetApplicablePromosReturnsOnlyEvaluatedTrue() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo activePromoA = mockPromo(PROMO_ID, true);
        Promo activePromoB = mockPromo(PROMO_ID + 1, true);

        when(activePromoA.evaluate(mockOrderPreview)).thenReturn(true);
        when(activePromoB.evaluate(mockOrderPreview)).thenReturn(false);

        when(promoRepository.findAll()).thenReturn(List.of(activePromoA, activePromoB));

        List<PromoShowDTO> result = promoService.getApplicablePromos(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD);

        assertEquals(1, result.size());
        assertEquals(activePromoA.getId(), result.getFirst().id());
        assertEquals(activePromoA.getName(), result.getFirst().name());
        assertEquals(activePromoA.getDescription(), result.getFirst().description());
        assertTrue(result.getFirst().active());
    }

    @Test
    public void testGetApplicablePromosIgnoresInactivePromos() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo activePromo = mockPromo(ACTIVE_PROMO_ID, true);
        Promo inactivePromo = mockPromo(INACTIVE_PROMO_ID, false);

        when(activePromo.evaluate(mockOrderPreview)).thenReturn(true);

        when(promoRepository.findAll()).thenReturn(List.of(activePromo, inactivePromo));

        List<PromoShowDTO> result = promoService.getApplicablePromos(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD);

        verify(inactivePromo, never()).evaluate(any());

        assertEquals(1, result.size());
        assertEquals(activePromo.getId(), result.getFirst().id());
        assertEquals(activePromo.getName(), result.getFirst().name());
        assertEquals(activePromo.getDescription(), result.getFirst().description());
        assertTrue(result.getFirst().active());
    }

    @Test
    public void testGetApplicablePromosWhenNoneEvaluateTrueReturnsEmptyList() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo activePromoA = mockPromo(PROMO_ID, true);
        Promo activePromoB = mockPromo(PROMO_ID + 1, true);

        when(activePromoA.evaluate(mockOrderPreview)).thenReturn(false);
        when(activePromoB.evaluate(mockOrderPreview)).thenReturn(false);

        when(promoRepository.findAll()).thenReturn(List.of(activePromoA, activePromoB));

        List<PromoShowDTO> result = promoService.getApplicablePromos(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD);

        assertEquals(0, result.size());
    }

    @Test
    public void testGetApplicablePromosWhenNoneActiveReturnsEmptyList() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo inactivePromoA = mockPromo(PROMO_ID, false);
        Promo inactivePromoB = mockPromo(PROMO_ID + 1, false);

        when(promoRepository.findAll()).thenReturn(List.of(inactivePromoA, inactivePromoB));

        List<PromoShowDTO> result = promoService.getApplicablePromos(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD);

        verify(inactivePromoA, never()).evaluate(any());
        verify(inactivePromoB, never()).evaluate(any());

        assertEquals(0, result.size());
    }

    @Test
    public void testGetApplicablePromosWhenRepositoryIsEmptyReturnsEmptyList() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        when(promoRepository.findAll()).thenReturn(List.of());

        List<PromoShowDTO> result = promoService.getApplicablePromos(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD);

        assertEquals(0, result.size());
    }

    @Test
    public void testGetApplicablePromosWhenFactoryFailsThrowsException() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        when(orderPreviewFactory.createFrom(orderCreateDTO, NONEXISTENT_USERNAME, PAYMENT_METHOD)).thenThrow(OpenApiResourceNotFoundException.class);

        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.getApplicablePromos(orderCreateDTO, NONEXISTENT_USERNAME, PAYMENT_METHOD));

        verify(promoRepository, never()).findAll();
    }

    @Test
    public void testApplyPromosSingleValidPromoAppliesAction() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo promo = mockPromo(PROMO_ID, true);
        when(promoRepository.findById(promo.getId())).thenReturn(Optional.of(promo));
        when(promo.evaluate(mockOrderPreview)).thenReturn(true);

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of(promo.getId()));

        promoService.applyPromos(promoApplyDTO, USER_USERNAME);

        verify(promo, times(1)).evaluate(any());
        verify(promo, times(1)).apply(any());
    }

    @Test
    public void testApplyPromosPromoEvaluatesFalseDoesNotApplyAction() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo promo = mockPromo(PROMO_ID, true);
        when(promoRepository.findById(promo.getId())).thenReturn(Optional.of(promo));
        when(promo.evaluate(mockOrderPreview)).thenReturn(false);

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of(promo.getId()));

        promoService.applyPromos(promoApplyDTO, USER_USERNAME);

        verify(promo, times(1)).evaluate(any());
        verify(promo, never()).apply(any());
    }

    @Test
    public void testApplyPromosInactivePromoDoesNotApplyAction() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo promo = mockPromo(PROMO_ID, false);
        when(promoRepository.findById(promo.getId())).thenReturn(Optional.of(promo));

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of(promo.getId()));

        promoService.applyPromos(promoApplyDTO, USER_USERNAME);

        verify(promo, never()).evaluate(any());
        verify(promo, never()).apply(any());
    }

    @Test
    public void testApplyPromosIdNotFoundDoesNotApplyAction() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        when(promoRepository.findById(NONEXISTENT_PROMO_ID)).thenReturn(Optional.empty());

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of(NONEXISTENT_PROMO_ID));

        promoService.applyPromos(promoApplyDTO, USER_USERNAME);
    }

    @Test
    public void testApplyPromosEmptyPromoIdListReturnsUnalteredOrder() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(mockOrderPreview.getTotal()).thenReturn(TOTAL);
        when(mockOrderPreview.getOriginalTotal()).thenReturn(TOTAL);
        PurchasableItem purchasableItem = createPurchasableItem();
        when(mockOrderPreview.getItems()).thenReturn(List.of(new OrderPreviewItem(purchasableItem, PURCHASABLE_PRICE)));
        PurchasableDTO purchasableDTO = createPurchasableDTO();
        when(mockOrderPreview.getPurchasableById(PURCHASABLE_ID)).thenReturn(purchasableDTO);
        when(mockOrderPreview.toOrderDTO()).thenReturn(orderCreateDTO);

        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of());

        OrderComparisonDTO result = promoService.applyPromos(promoApplyDTO, USER_USERNAME);

        verify(promoRepository, never()).findById(any());
        assertEquals(TOTAL, result.oldTotal());
        assertEquals(TOTAL, result.newTotal());
    }

    @Test
    public void testApplyPromosWithMultiplePromosAppliesOnlyValidOnes() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        OrderPreview mockOrderPreview = mock(OrderPreview.class);
        when(orderPreviewFactory.createFrom(orderCreateDTO, USER_USERNAME, PAYMENT_METHOD)).thenReturn(mockOrderPreview);

        Promo promoA = mockPromo(PROMO_ID, true);
        when(promoRepository.findById(promoA.getId())).thenReturn(Optional.of(promoA));
        when(promoA.evaluate(mockOrderPreview)).thenReturn(true);

        Promo promoB = mockPromo(PROMO_ID + 1, true);
        when(promoRepository.findById(promoB.getId())).thenReturn(Optional.of(promoB));
        when(promoB.evaluate(mockOrderPreview)).thenReturn(false);

        Promo promoC = mockPromo(PROMO_ID + 2, false);
        when(promoRepository.findById(promoC.getId())).thenReturn(Optional.of(promoC));

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of(promoA.getId(), promoB.getId(), promoC.getId()));

        promoService.applyPromos(promoApplyDTO, USER_USERNAME);

        verify(promoA, times(1)).evaluate(any());
        verify(promoA, times(1)).apply(any());
        verify(promoB, times(1)).evaluate(any());
        verify(promoB, never()).apply(any());
        verify(promoC, never()).evaluate(any());
        verify(promoC, never()).apply(any());
    }

    @Test
    public void testApplyPromosFactoryThrowsExceptionDoesNotContinue() {
        OrderCreateDTO orderCreateDTO = createOrderCreateDTO();

        when(orderPreviewFactory.createFrom(orderCreateDTO, NONEXISTENT_USERNAME, PAYMENT_METHOD)).thenThrow(OpenApiResourceNotFoundException.class);

        PromoApplyDTO promoApplyDTO = createPromoApplyDTO(orderCreateDTO, List.of());

        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.applyPromos(promoApplyDTO, NONEXISTENT_USERNAME));

        verify(promoRepository, never()).findById(any());
    }

    @Test
    public void testDeletePromoNotFoundThrowsException() {
        when(promoRepository.findById(NONEXISTENT_PROMO_ID)).thenReturn(Optional.empty());

        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.deletePromo(NONEXISTENT_PROMO_ID));

        verify(promoRepository, never()).save(any());
    }

    @Test
    public void testDeletePromoSwitchesActiveState() {
        Long promoId = PROMO_ID;
        Promo promo = new Promo(PROMO_NAME, PROMO_DESCRIPTION);
        assertTrue(promo.isActive());

        when(promoRepository.findById(promoId)).thenReturn(Optional.of(promo));

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.deletePromo(promoId);

        verify(promoRepository, times(1)).save(promoCaptor.capture());

        Promo savedPromo = promoCaptor.getValue();
        assertFalse(savedPromo.isActive());

        promoService.deletePromo(promoId);

        verify(promoRepository, times(2)).save(promoCaptor.capture());

        Promo reactivatedPromo = promoCaptor.getValue();
        assertTrue(reactivatedPromo.isActive());
    }
}
