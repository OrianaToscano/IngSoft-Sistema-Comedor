package ar.uba.fi.ingsoft1.buffet.promos.conditions;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.buy.category.BuyCategoryConditionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class ConditionMapperTest {

    @Mock
    private ConditionDtoMapper specificMapper;

    private ConditionMapper mapper;

    @BeforeEach
    public void setup() {
        specificMapper = mock(BuyCategoryConditionMapper.class);
        doReturn(BuyCategoryConditionDTO.class).when(specificMapper).supportedDtoClass();
        mapper = new ConditionMapper(List.of(specificMapper));
    }

    @Test
    public void testToEntityDelegatesToCorrectMapperWhenDTOIsSupported() {
        BuyCategoryConditionDTO dto = new BuyCategoryConditionDTO();

        Condition expected = mock(Condition.class);
        when(specificMapper.toEntity(dto)).thenReturn(expected);

        Condition actual = mapper.toEntity(dto);

        verify(specificMapper).toEntity(dto);
        assertEquals(expected, actual);
    }

    @Test
    public void testToEntityReturnsNullWhenDTOIsNull() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    public void testToEntityThrowsExceptionWhenNoMapperExistsForDTO() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toEntity(new ConditionDTO() {}));
    }
}
