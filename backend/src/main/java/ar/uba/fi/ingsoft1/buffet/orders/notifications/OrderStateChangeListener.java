package ar.uba.fi.ingsoft1.buffet.orders.notifications;

import ar.uba.fi.ingsoft1.buffet.common.mail.EmailService;
import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import ar.uba.fi.ingsoft1.buffet.orders.Order;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderMailVisitor;
import jakarta.mail.MessagingException;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderStateChangeListener {

    private final EmailService emailService;

    public OrderStateChangeListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @Async
    @EventListener
    public void handle(OrderStateChangeEvent event) {
        Order order = event.order();

        Optional<MailContent> maybeContent = order.getState().accept(new OrderMailVisitor(order));
        sendNotificationEmail(maybeContent);
    }

    private void sendNotificationEmail(Optional<MailContent> maybeContent) {
        if (maybeContent.isEmpty()) return;
        MailContent content = maybeContent.get();

        try {
            emailService.send(content);
        } catch (MessagingException e) {
            throw new RuntimeException("Email could not be sended", e);
        }
    }
}
