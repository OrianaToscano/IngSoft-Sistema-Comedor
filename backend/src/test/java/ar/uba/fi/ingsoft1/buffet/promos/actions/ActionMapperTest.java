package ar.uba.fi.ingsoft1.buffet.promos.actions;

import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.add.purchasable.AddPurchasableActionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class ActionMapperTest {

    @Mock
    private ActionDtoMapper specificMapper;

    private ActionMapper mapper;

    @BeforeEach
    public void setup() {
        specificMapper = mock(AddPurchasableActionMapper.class);
        doReturn(AddPurchasableActionDTO.class).when(specificMapper).supportedDtoClass();
        mapper = new ActionMapper(List.of(specificMapper));
    }

    @Test
    public void testToEntityDelegatesToCorrectMapperWhenDTOIsSupported() {
        AddPurchasableActionDTO dto = new AddPurchasableActionDTO();

        Action expected = mock(Action.class);
        when(specificMapper.toEntity(dto)).thenReturn(expected);

        Action actual = mapper.toEntity(dto);

        verify(specificMapper).toEntity(dto);
        assertEquals(expected, actual);
    }

    @Test
    public void testToEntityReturnsNullWhenDTOIsNull() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    public void testToEntityThrowsExceptionWhenNoMapperExistsForDTO() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toEntity(new ActionDTO() {}));
    }
}
