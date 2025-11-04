package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.*;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.purchasables.IngredientGetterVisitor;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableRepository;
import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserRepository;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderPurchasablesRepository orderPurchasablesRepository;
    private final PurchasableRepository purchasableRepository;
    private final IngredientRepository ingredientRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository, OrderPurchasablesRepository orderPurchasablesRepository, PurchasableRepository purchasableRepository, IngredientRepository ingredientRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.orderPurchasablesRepository = orderPurchasablesRepository;
        this.purchasableRepository = purchasableRepository;
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional
    public OrderCreationResult createOrder(OrderCreateDTO data) {
        try {
            saveOrder(data);
            return OrderCreationResult.createSuccess();
        } catch (NotEnoughStockException e) {
            List<PurchasableItem> filtered = getPurchasablesWithNotEnoughIngredients(data.purchasables());
            return OrderCreationResult.createFailure(filtered);
        }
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
                .map(PurchasableItem::new)
                .toList();
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OpenApiResourceNotFoundException("Order not found"));

        order.cancel();
        orderRepository.save(order);
    }

    private void saveOrder(OrderCreateDTO data) {
        validateThereIsEnoughStock(data.purchasables());

        User user = userRepository.findByUsername(data.username())
                .orElseThrow();
        Order order = orderRepository.save(new Order(user, data.total()));

        for (PurchasableItem item : data.purchasables()) {
            OrderPurchasable orderItem = createOrderPurchasable(order, item);
            orderPurchasablesRepository.save(orderItem);
        }
    }

    @Transactional
    public void updateOrderToNextStep(Long orderId, String username) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OpenApiResourceNotFoundException("Order not found"));
        User employee = userRepository.findByUsername(username)
                .orElseThrow();

        if (order.getEmployee() == null) {
            List<PurchasableItem> purchasables = getOrderPurchasables(order);
            validateThereIsEnoughStock(purchasables);

            discountStockFromIngredients(purchasables);

            order.setEmployee(employee);
        } else if (!order.getEmployee().getUsername().equals(username)) {
            throw new AccessDeniedException("Employee requesting update did not accept this order");
        }

        order.advanceToNextStep();
        orderRepository.save(order);
    }

    private void discountStockFromIngredients(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = getAllRequiredIngredients(purchasables);
        List<Ingredient> ingredientsForUpdate = ingredientRepository.findAllById(requiredIngredients.keySet());

        for (Ingredient ingredient : ingredientsForUpdate) {
            Long id = ingredient.getId();
            Integer stockNeeded = requiredIngredients.getOrDefault(id, 0);

            int currentStock = ingredient.getStock();
            ingredient.setStock(currentStock - stockNeeded);
        }

        ingredientRepository.saveAll(ingredientsForUpdate);
    }

    private List<PurchasableItem> getPurchasablesWithNotEnoughIngredients(List<PurchasableItem> purchasables) {
        List<PurchasableItem> filteredPurchasables = new ArrayList<>();

        Map<Long, Integer> ingredientStocks = getAllAvailableIngredientsForOrder(purchasables);

        for (PurchasableItem item : purchasables) {
            Purchasable purchasable = purchasableRepository.findById(item.id()).orElseThrow();

            Map<Long, Integer> requiredIngredients = purchasable.accept(new IngredientGetterVisitor(purchasableRepository));

            int availablePurchasableAmount = computeAndConsumeAvailableQuantity(requiredIngredients, ingredientStocks, item);
            filteredPurchasables.add(new PurchasableItem(item.id(), item.name(), availablePurchasableAmount));
        }

        return filteredPurchasables;
    }

    private boolean notEnoughIngredientsToMake(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks) {
        for (Map.Entry<Long, Integer> required : requiredIngredients.entrySet()) {
            Integer availableAmount = ingredientStocks.get(required.getKey());

            if (availableAmount < required.getValue()) {
                return true;
            }
        }

        return false;
    }

    private Map<Long, Integer> getAllAvailableIngredientsForOrder(List<PurchasableItem> purchasables) {
        return ingredientRepository.findAllById(getAllRequiredIngredients(purchasables).keySet())
                .stream()
                .collect(Collectors.toMap(Ingredient::getId, Ingredient::getStock));
    }

    private Map<Long, Integer> getAllRequiredIngredients(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = new HashMap<>();

        for (PurchasableItem item : purchasables) {
            updateRequiredIngredientsWith(requiredIngredients, item);
        }

        return requiredIngredients;
    }

    private void updateRequiredIngredientsWith(Map<Long, Integer> requiredIngredients, PurchasableItem item) {
        Purchasable purchasable = purchasableRepository.findById(item.id())
                .orElseThrow(() -> new PurchasableNotFoundException("Purchasable cannot be added because it does not exist."));

        Map<Long, Integer> purchasableIngredients = purchasable.accept(new IngredientGetterVisitor(purchasableRepository));

        addAllIngredientsFrom(requiredIngredients, purchasableIngredients, item.amount());
    }

    private void addAllIngredientsFrom(Map<Long, Integer> requiredIngredients, Map<Long, Integer> purchasableIngredients, Integer itemAmount) {
        for (Map.Entry<Long, Integer> ingredient : purchasableIngredients.entrySet()) {
            Integer newAmount = requiredIngredients.getOrDefault(ingredient.getKey(), 0) + ingredient.getValue() * itemAmount;
            requiredIngredients.put(ingredient.getKey(), newAmount);
        }
    }

    private boolean isOneIngredientNotAvailable(Map<Long, Integer> requiredIngredients, List<Ingredient> ingredients) {
        return ingredients.stream()
                .anyMatch(ingredient -> ingredient.getStock() < requiredIngredients.getOrDefault(ingredient.getId(), ingredient.getStock()-1));
    }

    private int computeAndConsumeAvailableQuantity(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks, PurchasableItem item) {
        int availablePurchasableAmount = 0;

        while (availablePurchasableAmount < item.amount()) {
            if (notEnoughIngredientsToMake(requiredIngredients, ingredientStocks)) {
                break;
            }

            availablePurchasableAmount++;
            consumeIngredientsForPurchasable(requiredIngredients, ingredientStocks);
        }

        return availablePurchasableAmount;
    }

    private void consumeIngredientsForPurchasable(Map<Long, Integer> requiredIngredients, Map<Long, Integer> ingredientStocks) {
        requiredIngredients.forEach((id, amount) ->
                ingredientStocks.put(id, ingredientStocks.get(id) - amount)
        );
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

    private void validateThereIsEnoughStock(List<PurchasableItem> purchasables) {
        Map<Long, Integer> requiredIngredients = getAllRequiredIngredients(purchasables);
        List<Ingredient> ingredients = ingredientRepository.findAllById(requiredIngredients.keySet());

        if (isOneIngredientNotAvailable(requiredIngredients, ingredients)) {
            throw new NotEnoughStockException();
        }
    }

    private String getStatusNameIfExits(OrderStatus status) {
        return status != null ? status.toString().toUpperCase() : null;
    }

}
