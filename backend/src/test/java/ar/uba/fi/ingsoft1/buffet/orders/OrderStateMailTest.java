package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.mail.EmailService;
import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import ar.uba.fi.ingsoft1.buffet.orders.notifications.OrderStateChangeEvent;
import ar.uba.fi.ingsoft1.buffet.orders.notifications.OrderStateChangeListener;
import ar.uba.fi.ingsoft1.buffet.orders.states.*;
import ar.uba.fi.ingsoft1.buffet.user.User;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

public class OrderStateMailTest {

    private static final String COMPLETED_SUBJECT = "Tu pedido ya está listo para ser retirado";
    private static final String COMPLETED_BODY = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> ya se completó, te pedimos que pases por el comedor para retirarla lo antes posible.</p>
                <p>En caso de haber seleccionado método de pago en efectivo, no olvides traerlo.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """;
    private static final String PREPARING_SUBJECT = "Tu pedido comenzó a prepararse";
    private static final String PREPARING_BODY = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> fue tomada por uno de nuestros empleados, por lo que estará lista en la brevedad.</p>
                <p>Te solicitamos que estés atento a tu correo para poder retirar tu pedido lo antes posibles.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """;
    private static final String CANCELED_SUBJECT = "Tu pedido fue cancelado";
    private static final String CANCELED_BODY = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> se canceló.</p>
                <p>Si lo canceló por propia cuenta entonces puede ignorar el resto de este correo.</p>
                <p>De no ser el caso, lamentamos informarle que alguno de los productos o combos solicitados se quedó sin stock
                antes de poder ser aceptado por alguno de nuestros empleados.
                <br>Si el pago fue hecho por métodos digitales, su dinero será devuelto en la brevedad a su cuenta.</p>
                <p>Nuevamente, lamentamos las inconveniencias.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """;

    Order testOrder;
    User testUser;
    EmailService emailService;

    @BeforeEach
    void setUp() throws MessagingException {
        testOrder = mock(Order.class);
        when(testOrder.getId()).thenReturn(1L);

        testUser = mock(User.class);
        when(testUser.getName()).thenReturn("John Test");
        when(testUser.getEmail()).thenReturn("johntest@example.com");
        when(testUser.getUsername()).thenReturn("johntest");

        when(testOrder.getUser()).thenReturn(testUser);

        emailService = mock(EmailService.class);
    }

    @Test
    void shouldSendEmailWhenStatesChangesToPreparing() throws MessagingException {
        MailContent content = new MailContent(testUser.getEmail(), "example", "body example");
        OrderStateChangeListener listener = new OrderStateChangeListener(emailService);
        PendingState state = mock(PendingState.class);

        when(testOrder.getState()).thenReturn(state);
        when(state.accept(any())).thenReturn(Optional.of(content));

        listener.handle(new OrderStateChangeEvent(testOrder));

        verify(emailService).send(content);
    }

    @Test
    void completedStateMailVisitorHasMailContent() {

        CompletedState state = new CompletedState();

        MailContent expectedContent = new MailContent(
                testUser.getEmail(),
                COMPLETED_SUBJECT,
                COMPLETED_BODY
        );

        Optional<MailContent> content = state.accept(new OrderMailVisitor(testOrder));

        assertTrue(content.isPresent());
        assertTwoMailContentsAreEqual(expectedContent, content.get());
    }

    @Test
    void preparingStateMailVisitorHasMailContent() {

        PreparingState state = new PreparingState();

        MailContent expectedContent = new MailContent(
                testUser.getEmail(),
                PREPARING_SUBJECT,
                PREPARING_BODY
        );

        Optional<MailContent> content = state.accept(new OrderMailVisitor(testOrder));

        assertTrue(content.isPresent());
        assertTwoMailContentsAreEqual(expectedContent, content.get());
    }

    @Test
    void canceledStateMailVisitorHasMailContent() {

        CanceledState state = new CanceledState();

        MailContent expectedContent = new MailContent(
                testUser.getEmail(),
                CANCELED_SUBJECT,
                CANCELED_BODY
        );

        Optional<MailContent> content = state.accept(new OrderMailVisitor(testOrder));

        assertTrue(content.isPresent());
        assertTwoMailContentsAreEqual(expectedContent, content.get());
    }

    @Test
    void pendingStateMailVisitorDoesNotHaveMailContent() {

        PendingState state = new PendingState();

        Optional<MailContent> content = state.accept(new OrderMailVisitor(testOrder));
        assertTrue(content.isEmpty());
    }

    @Test
    void deliveredStateMailVisitorDoesNotHaveMailContent() {

        DeliveredState state = new DeliveredState();

        Optional<MailContent> content = state.accept(new OrderMailVisitor(testOrder));
        assertTrue(content.isEmpty());
    }

    private void assertTwoMailContentsAreEqual(MailContent expected, MailContent actual) {
        assertEquals(expected.receiverEmail(), actual.receiverEmail());
        assertEquals(expected.subject(), actual.subject());

        String formattedExpectedBody = expected.body().formatted(testUser.getName(), testOrder.getId());
        assertEquals(formattedExpectedBody, actual.body());
    }
}
