package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.day.DayConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ActionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ConditionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.OrderPreviewFactory;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableService;
import ar.uba.fi.ingsoft1.buffet.user.UserService;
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

    private static final String PROMO_NAME = "promo_name";
    private static final String PROMO_DESCRIPTION = "promo_description";

    @Mock
    private PromoRepository promoRepository;

    @Mock
    private ConditionFactory conditionFactory;

    @Mock
    private ActionFactory actionFactory;

    @Mock
    private OrderPreviewFactory orderPreviewFactory;

    @Mock
    private PurchasableService purchasableService;

    @Mock
    private UserService userService;

    @InjectMocks
    private PromoService promoService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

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
    public void testDeletePromo() {
        Long promoId = 1L;
        Promo mockPromo = mock(Promo.class);

        when(mockPromo.isActive()).thenReturn(true);
        when(promoRepository.findById(promoId)).thenReturn(Optional.of(mockPromo));

        promoService.deletePromo(promoId);

        verify(mockPromo, times(1)).switchActive();
        verify(promoRepository, times(1)).save(mockPromo);
    }

    @Test
    public void testDeletePromoNotFoundThrowsException() {
        Long promoId = 99L;

        when(promoRepository.findById(promoId)).thenReturn(Optional.empty());

        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.deletePromo(promoId));

        verify(promoRepository, never()).save(any());
    }

    @Test
    public void testDeletePromoNotActiveThrowsException() {
        Long promoId = 1L;
        Promo mockPromo = mock(Promo.class);

        when(mockPromo.isActive()).thenReturn(false);
        when(promoRepository.findById(promoId)).thenReturn(Optional.of(mockPromo));

        // TODO: revisar lógica de switch
        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.deletePromo(promoId));

        verify(promoRepository, never()).save(any());
    }
}
