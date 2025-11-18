package ar.uba.fi.ingsoft1.buffet.orders.states;

import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import ar.uba.fi.ingsoft1.buffet.orders.Order;

import java.util.Optional;

public class OrderMailVisitor implements OrderStateVisitor<Optional<MailContent>> {

    private final Order order;

    public OrderMailVisitor(Order order) {
        this.order = order;
    }

    @Override
    public Optional<MailContent> visit(PendingState state) {
        return Optional.empty();
    }

    @Override
    public Optional<MailContent> visit(PreparingState state) {
        String subject = "Tu pedido comenzó a prepararse";
        String mailBody = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> fue tomada por uno de nuestros empleados, por lo que estará lista en la brevedad.</p>
                <p>Te solicitamos que estés atento a tu correo para poder retirar tu pedido lo antes posibles.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """.formatted(order.getUser().getName(), order.getId());

        return filledMailContent(subject, mailBody);
    }

    @Override
    public Optional<MailContent> visit(CompletedState state) {
        String subject = "Tu pedido ya está listo para ser retirado";
        String mailBody = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> ya se completó, te pedimos que pases por el comedor para retirarla lo antes posible.</p>
                <p>En caso de haber seleccionado método de pago en efectivo, no olvides traerlo.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """.formatted(order.getUser().getName(), order.getId());

        return filledMailContent(subject, mailBody);
    }

    @Override
    public Optional<MailContent> visit(DeliveredState state) {
        return Optional.empty();
    }

    @Override
    public Optional<MailContent> visit(CanceledState state) {
        String subject = "Tu pedido fue cancelado";
        String mailBody = """
                <p>Hola %s,
                <br>Tu orden con id #<strong>%d</strong> se canceló.</p>
                <p>Si lo canceló por propia cuenta entonces puede ignorar el resto de este correo.</p>
                <p>De no ser el caso, lamentamos informarle que alguno de los productos o combos solicitados se quedó sin stock
                antes de poder ser aceptado por alguno de nuestros empleados.
                <br>Si el pago fue hecho por métodos digitales, su dinero será devuelto en la brevedad a su cuenta.</p>
                <p>Nuevamente, lamentamos las inconveniencias.</p>
                <p>Saludos,<br>El equipo de Soporte</p>
                """.formatted(order.getUser().getName(), order.getId());

        return filledMailContent(subject, mailBody);
    }

    public Optional<MailContent> filledMailContent(String subject, String body) {
        return Optional.of(new MailContent(order.getUser().getEmail(), subject, body));
    }

}
