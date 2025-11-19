package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughCreditException;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.notifications.OrderStateChangeEvent;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderCreationResult;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasable;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasableId;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasablesRepository;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableRepository;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.stock.StockOrderService;
import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserRepository;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderPurchasablesRepository orderPurchasablesRepository;
    private final PurchasableRepository purchasableRepository;
    private final StockOrderService stockService;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            OrderPurchasablesRepository orderPurchasablesRepository,
            PurchasableRepository purchasableRepository,
            StockOrderService stockService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.orderPurchasablesRepository = orderPurchasablesRepository;
        this.purchasableRepository = purchasableRepository;
        this.stockService = stockService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public OrderCreationResult createOrder(OrderCreateDTO data, String username) {
        try {
            saveOrder(data, username);
        } catch (NotEnoughStockException e) {
            List<PurchasableItem> filtered = stockService.getPurchasablesWithNotEnoughIngredients(data.purchasables());
            return OrderCreationResult.createFailure(e.getMessage(), filtered);
        }

        return OrderCreationResult.createSuccess();
    }

    public OrderDTO getOrderById(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OpenApiResourceNotFoundException("Order not found"));

        return new OrderDTO(order, getOrderPurchasables(order));
    }

    public List<OrderDTO> getOrders(String username, OrderStatus status) {
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Order> orders;
        if (user.getRole().equals(SecurityConfig.USER_ROLE)) {
            orders = orderRepository.findUserOrdersByStatus(getStatusNameIfExits(status), username);
        } else {
            orders = orderRepository.findAllOrdersByStatus(getStatusNameIfExits(status));
        }

        return orders.stream()
                .map(order -> {
                    List<PurchasableItem> items = getOrderPurchasables(order);
                    return new OrderDTO(order, items);
                })
                .toList();
    }

    private List<PurchasableItem> getOrderPurchasables(Order order) {
        List<OrderPurchasable> orderPurchasables = orderPurchasablesRepository.findByOrder(order);
        return orderPurchasables.stream()
                .map(item -> new PurchasableItem(item.getPurchasable(), item.getAmount()))
                .toList();
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OpenApiResourceNotFoundException("Order not found"));

        User user = userRepository.findByUsername(order.getUsername())
                .orElseThrow();

        PaymentMethod paymentMethod = PaymentMethod.valueOf(order.getPaymentMethod());


        order.cancel();
        if (paymentMethod.equals(PaymentMethod.FIUBA_CREDITS)) {
            restoreCredits(order, user);
        }

        orderRepository.save(order);

        eventPublisher.publishEvent(new OrderStateChangeEvent(order));
    }

    private void saveOrder(OrderCreateDTO data, String username) {
        stockService.validateThereIsEnoughStock(data.purchasables());

        User user = userRepository.findByUsername(username)
                .orElseThrow();

        PaymentMethod paymentMethod = PaymentMethod.valueOf(data.paymentMethod());

        if (paymentMethod.equals(PaymentMethod.FIUBA_CREDITS)) {
            user = discountCredits(data, user);
        }

        Order order = new Order(user, data.total());
        order.setPaymentMethod(data.paymentMethod());
        order = orderRepository.save(order);

        for (PurchasableItem item : data.purchasables()) {
            OrderPurchasable orderItem = createOrderPurchasable(order, item);
            orderPurchasablesRepository.save(orderItem);
        }

        eventPublisher.publishEvent(new OrderStateChangeEvent(order));
    }

    private User discountCredits(OrderCreateDTO data, User user) {
        if (user.getCredit() < data.total()) {
            throw new NotEnoughCreditException();
        }

        user.setCredit(user.getCredit() - data.total());
        return userRepository.save(user);
    }

    private void restoreCredits(Order order, User user) {
        user.setCredit(user.getCredit() + order.getFinalPrice());
        userRepository.save(user);
    }

    @Transactional
    public void updateOrderToNextStep(Long orderId, String username) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OpenApiResourceNotFoundException("Order not found"));
        User employee = userRepository.findByUsername(username)
                .orElseThrow();

        if (order.getEmployee() == null) {
            List<PurchasableItem> purchasables = getOrderPurchasables(order);
            stockService.validateThereIsEnoughStock(purchasables);

            stockService.discountStockFromIngredients(purchasables);

            order.setEmployee(employee);
        } else if (!order.getEmployee().getUsername().equals(username)) {
            throw new AccessDeniedException("Employee requesting update did not accept this order");
        }

        order.advanceToNextStep();
        orderRepository.save(order);

        eventPublisher.publishEvent(new OrderStateChangeEvent(order));
    }

    private OrderPurchasable createOrderPurchasable(Order order, PurchasableItem item) {
        Purchasable purchasable = purchasableRepository.findById(item.id())
                .orElseThrow();

        return new OrderPurchasable(
                new OrderPurchasableId(order.getId(), item.id()),
                order,
                purchasable,
                item.amount());
    }

    private String getStatusNameIfExits(OrderStatus status) {
        return status != null ? status.toString().toUpperCase() : null;
    }
}
