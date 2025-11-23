package ar.uba.fi.ingsoft1.buffet.promos.preview;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class OrderPreviewBuilderTest {

    private static final Float TOTAL = 1000F;
    private static final String CASH = "CASH";

    private static final Long ID = 1L;
    private static final String NAME = "burger";
    private static final Integer AMOUNT = 2;

    private static final String USERNAME = "user";
    private static final String MAIL = "user@mail.com";
    private static final String ROLE = "USER";

    @Test
    public void testBuildCreatesOrderPreviewWithCorrectFields() {
        OrderPreviewBuilder builder = new OrderPreviewBuilder();
        OrderCreateDTO dto = new OrderCreateDTO(List.of(), TOTAL, CASH);

        OrderPreviewItem mock = mock(OrderPreviewItem.class);
        PurchasableItem item = new PurchasableItem(ID, NAME, AMOUNT);
        when(mock.toPurchasableItem()).thenReturn(item);

        OrderPreview preview = builder
                .setOrder(dto)
                .setPaymentMethod(CASH)
                .setUsername(USERNAME)
                .setMail(MAIL)
                .setRole(ROLE)
                .setPurchasables(new HashMap<>())
                .addItem(mock)
                .build();

        assertNotNull(preview);
        assertEquals(USERNAME, preview.getUsername());
        assertEquals(MAIL, preview.getMail());
        assertEquals(ROLE, preview.getRole());
        assertEquals(PaymentMethod.CASH, preview.getPaymentMethod());
        assertEquals(1, preview.getItems().size());
    }

    @Test
    public void testSetPaymentMethodThrowsExceptionWhenInvalidPaymentMethod() {
        OrderPreviewBuilder builder = new OrderPreviewBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.setPaymentMethod("BTC"));
    }
}
