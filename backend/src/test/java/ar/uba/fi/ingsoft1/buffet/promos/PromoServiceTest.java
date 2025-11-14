package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryCondition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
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
    private static final String DISCOUNT_TYPE_PERCENTAGE = "PERCENTAGE";
    private static final Integer DISCOUNT_VALUE_PERCENTAGE = 50;

    @Mock
    private PromoRepository promoRepository;

    @Mock
    private ConditionMapper conditionMapper;

    @InjectMocks
    private PromoService promoService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreatePromoWithBuyCategoryConditionAndTotalDiscountAction() {
        ConditionDTO conditionDTO = new BuyCategoryConditionDTO();
        List<ConditionDTO> conditions = List.of(conditionDTO);

        Condition condition = new BuyCategoryCondition(new BuyCategoryConditionDTO());

        when(conditionMapper.toEntity(conditionDTO)).thenReturn(condition);

        ActionDTO actionDTO = new TotalDiscountActionDTO(DISCOUNT_TYPE_PERCENTAGE, DISCOUNT_VALUE_PERCENTAGE);
        List<ActionDTO> actions = List.of(actionDTO);

        // Action action = new TotalDiscountAction(new TotalDiscountActionDTO(DISCOUNT_TYPE, DISCOUNT_VALUE));

        // when(actionMapper.toEntity(actionDTO)).thenReturn(action);

        PromoCreateDTO promoCreateDTO = new PromoCreateDTO(PROMO_NAME, PROMO_DESCRIPTION, conditions, actions);

        ArgumentCaptor<Promo> promoCaptor = ArgumentCaptor.forClass(Promo.class);

        promoService.createPromo(promoCreateDTO);

        verify(promoRepository, times(1)).save(promoCaptor.capture());

        Promo savedPromo = promoCaptor.getValue();

        assertNotNull(savedPromo);
        assertEquals(PROMO_NAME, savedPromo.getName());
        assertEquals(PROMO_DESCRIPTION, savedPromo.getDescription());

        assertNotNull(savedPromo.getCondition());
        assertEquals(condition, savedPromo.getCondition());

        assertNotNull(savedPromo.getAction());
        // assertEquals(action, savedPromo.getAction());
    }

    @Test
    public void testDeletePromo() {
        Long promoId = 1L;
        Promo mockPromo = mock(Promo.class);

        when(mockPromo.isActive()).thenReturn(true);
        when(promoRepository.findById(promoId)).thenReturn(Optional.of(mockPromo));

        promoService.deletePromo(promoId);

        verify(mockPromo, times(1)).logicallyDelete();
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

        assertThrows(OpenApiResourceNotFoundException.class, () -> promoService.deletePromo(promoId));

        verify(promoRepository, never()).save(any());
    }
}
