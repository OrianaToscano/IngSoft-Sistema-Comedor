package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughCreditException;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.buffet.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderUserDTO;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasable;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasablesRepository;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.promos.enums.PaymentMethod;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableRepository;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.Product;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.stock.StockOrderService;
import ar.uba.fi.ingsoft1.buffet.stock.StockService;
import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserRepository;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springdoc.api.OpenApiResourceNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderServiceTest {

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMPLOYEE_USERNAME = "employee1";
    private static final Float TEST_TOTAL = 100.0f;
    private static final Long TEST_ORDER_ID = 1L;
    private static final Long TEST_PURCHASABLE_ID = 1L;
    private static final Long TEST_INGREDIENT_ID = 1L;
    private static final int TEST_REQUIRED_AMOUNT = 5;
    private static final String TEST_PURCHASABLE_NAME = "Test Product";
    private static final String TEST_PAYMENT_METHOD = "FIUBA_CREDITS";

    private PasswordResetService passwordResetService;

    private OrderService orderService;

    private OrderRepository orderRepository;

    private UserRepository userRepository;

    private OrderPurchasablesRepository orderPurchasablesRepository;

    private PurchasableRepository purchasableRepository;

    private IngredientRepository ingredientRepository;

    private StockOrderService stockService;

    private User testUser;
    private OrderUserDTO testUserDTO;
    private User testEmployee;
    private Order testOrder;
    private Order testOtherOrder;
    private OrderCreateDTO testOrderCreateDTO;
    private List<PurchasableItem> testPurchasableItems;
    private Purchasable testPurchasable;
    private Ingredient testIngredient;

    @BeforeEach
    void setup() {
        testUser = new User(TEST_USERNAME, "password", SecurityConfig.USER_ROLE, "Test", "User", "test@example.com", 25, "Male", "Test Address", null);
        testUser.setCredit(TEST_TOTAL*10);
        testEmployee = new User(TEST_EMPLOYEE_USERNAME, "password", "EMPLOYEE", "Employee", "User", "employee@example.com", 30, "Male", "Employee Address", null);


        testUserDTO = new OrderUserDTO(testUser);
        mockOrderBehaviour();


        testPurchasableItems = List.of(
                new PurchasableItem(TEST_PURCHASABLE_ID, "Test Product", 1)
        );

        testOrderCreateDTO = new OrderCreateDTO(
                testPurchasableItems,
                TEST_TOTAL,
                TEST_PAYMENT_METHOD
        );
        testPurchasable = new Product(TEST_PURCHASABLE_NAME, "Test Description", "Test Category", 50.0f,
                Map.of(TEST_INGREDIENT_ID, 5));

        testIngredient = mock();
        when(testIngredient.getId()).thenReturn(TEST_INGREDIENT_ID);
        when(testIngredient.getStock()).thenReturn(TEST_REQUIRED_AMOUNT * 5);
        doNothing().when(testIngredient).setStock(any(int.class));

        mockDependencies();
        initService();

        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);
        when(userRepository.findByUsername(TEST_EMPLOYEE_USERNAME)).thenReturn(Optional.of(testEmployee));
        when(purchasableRepository.findById(TEST_PURCHASABLE_ID)).thenReturn(Optional.of(testPurchasable));
        when(ingredientRepository.findAllById(any())).thenReturn(List.of(testIngredient));
        mockOrderRepositoryBehaviour();
    }

    private void mockOrderRepositoryBehaviour() {
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        when(orderRepository.findAll()).thenReturn(List.of(testOrder, testOtherOrder));
        when(orderRepository.findAllOrdersByStatus(OrderStatus.PENDING.toString())).thenReturn(List.of(testOrder));
        when(orderRepository.findAllOrdersByStatus(OrderStatus.COMPLETED.toString())).thenReturn(List.of());

        when(orderRepository.findUserOrdersByStatus(OrderStatus.PENDING.toString(), TEST_USERNAME)).thenReturn(List.of(testOrder));
        when(orderRepository.findUserOrdersByStatus(OrderStatus.COMPLETED.toString(), TEST_USERNAME)).thenReturn(List.of());


        when(orderRepository.findAllOrdersByStatus(null)).thenReturn(List.of(testOrder, testOtherOrder));
        when(orderRepository.findUserOrdersByStatus(null, TEST_USERNAME)).thenReturn(List.of(testOrder, testOtherOrder));
    }

    private void mockOrderBehaviour() {
        testOrder = mock(Order.class);

        when(testOrder.getId()).thenReturn(TEST_ORDER_ID);
        when(testOrder.getStatus()).thenReturn(OrderStatus.PENDING);
        when(testOrder.getUser()).thenReturn(testUser);
        when(testOrder.getEmployee()).thenReturn(null);
        when(testOrder.getFinalPrice()).thenReturn(TEST_TOTAL);
        when(testOrder.getAcceptedAt()).thenReturn(null);
        when(testOrder.getCompletedAt()).thenReturn(null);

        testOtherOrder = mock(Order.class);
        when(testOtherOrder.getId()).thenReturn(TEST_ORDER_ID + 1);
        when(testOtherOrder.getStatus()).thenReturn(OrderStatus.COMPLETED);
        when(testOtherOrder.getUser()).thenReturn(testUser);
        when(testOtherOrder.getEmployee()).thenReturn(null);
        when(testOtherOrder.getFinalPrice()).thenReturn(TEST_TOTAL * 2);
        when(testOtherOrder.getAcceptedAt()).thenReturn(null);
        when(testOtherOrder.getCompletedAt()).thenReturn(null);
    }

    private void mockDependencies() {
        orderRepository = mock();
        userRepository = mock();
        orderPurchasablesRepository = mock();
        purchasableRepository = mock();
        ingredientRepository = mock();
        stockService = new StockService(ingredientRepository, purchasableRepository);
    }

    private void initService() {
        orderService = new OrderService(
                orderRepository,
                userRepository,
                orderPurchasablesRepository,
                purchasableRepository,
                stockService
        );
    }

    @Test
    void testCreateOrderOnePurchasableSuccess() {
        // enough stock
        when(testIngredient.getStock()).thenReturn(TEST_REQUIRED_AMOUNT);

        orderService.createOrder(testOrderCreateDTO, TEST_USERNAME);

        verify(orderRepository).save(any(Order.class));
        verify(ingredientRepository).findAllById(any(Set.class));
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(orderPurchasablesRepository).save(any(OrderPurchasable.class));
    }

    @Test
    void testCreateOrderNotEnoughStock() {
        // not enough stock
        when(testIngredient.getStock()).thenReturn(TEST_REQUIRED_AMOUNT - 1);

        orderService.createOrder(testOrderCreateDTO, TEST_USERNAME);

        verify(orderRepository, never()).save(any(Order.class));
        verify(orderPurchasablesRepository, never()).save(any(OrderPurchasable.class));
    }

    @Test
    void testGetOrderByIdSuccess() {
        when(orderRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(testOrder));

        OrderPurchasable orderPurchasable = mock(OrderPurchasable.class);
        Purchasable mockPurchasable = mock(Purchasable.class);
        when(mockPurchasable.getId()).thenReturn(TEST_PURCHASABLE_ID);
        when(mockPurchasable.getName()).thenReturn(TEST_PURCHASABLE_NAME);

        when(orderPurchasable.getPurchasable()).thenReturn(mockPurchasable);
        when(orderPurchasable.getAmount()).thenReturn(1);

        when(orderPurchasablesRepository.findByOrder(testOrder)).thenReturn(List.of(orderPurchasable));

        OrderDTO orderDTO = orderService.getOrderById(TEST_ORDER_ID);

        assertNotNull(orderDTO);
        assertEquals(TEST_ORDER_ID, orderDTO.id());
        assertEquals(OrderStatus.PENDING, orderDTO.state());
        assertEquals(testUserDTO, orderDTO.user());
        assertEquals(null, orderDTO.employee());
        assertEquals(TEST_TOTAL, orderDTO.total());
        assertEquals(null, orderDTO.acceptedAt());
        assertEquals(null, orderDTO.completedAt());
        assertEquals(testPurchasableItems, orderDTO.purchasables());
    }


    @Test
    void testUpdateOrderWithAsignedEmployee() throws Exception {
        when(orderRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(testOrder));
        when(testOrder.getEmployee()).thenReturn(testEmployee);

        orderService.updateOrderToNextStep(TEST_ORDER_ID, TEST_EMPLOYEE_USERNAME);

        verify(testOrder).advanceToNextStep();
        verify(orderRepository).save(testOrder);
    }


    @Test
    void testUpdateOrderWithoutEnoughStock() throws Exception {
        when(orderRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(testOrder));
        when(testOrder.getEmployee()).thenReturn(null);

        // mocks not enough stock
        doThrow(new NotEnoughStockException()).when(testOrder).setEmployee(any(User.class));

        boolean exceptionThrown = false;
        try {
            orderService.updateOrderToNextStep(TEST_ORDER_ID, TEST_EMPLOYEE_USERNAME);
        } catch (NotEnoughStockException e) {
            exceptionThrown = true;
            verify(testOrder, never()).advanceToNextStep();
            verify(orderRepository, never()).save(testOrder);
            return;
        }
        assertTrue(exceptionThrown);
    }

    @Test
    void testUpdateOrderDiscountsStock() {
        Order order = mock(Order.class);
        when(orderRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(order));
        when(order.getEmployee()).thenReturn(null);

        orderService.updateOrderToNextStep(TEST_ORDER_ID, TEST_EMPLOYEE_USERNAME);

        verify(order).advanceToNextStep();
        verify(orderRepository).save(order);

        verify(testIngredient).setStock(anyInt());
        verify(ingredientRepository).saveAll(List.of(testIngredient));
    }

    @Test
    void testGetOrdersWithStatus() {

        List<OrderDTO> pendingOrders = orderService.getOrders(TEST_USERNAME, OrderStatus.PENDING);

        verify(orderRepository).findUserOrdersByStatus(OrderStatus.PENDING.toString(), TEST_USERNAME);
        assertFalse(pendingOrders.isEmpty());
        assertEquals(1, pendingOrders.size());
        OrderDTO found = pendingOrders.get(0);
        assertEquals(TEST_ORDER_ID, found.id());
        assertEquals(OrderStatus.PENDING, found.state());
        assertEquals(testUserDTO, found.user());
        assertEquals(null, found.employee());
        assertEquals(TEST_TOTAL, found.total());
        assertEquals(null, found.acceptedAt());
        assertEquals(null, found.completedAt());
    }

    @Test
    void testGetOrdersWithoutStatus() {

        OrderPurchasable orderPurchasable1 = mock(OrderPurchasable.class);
        Purchasable mockPurchasable = mock(Purchasable.class);
        when(mockPurchasable.getId()).thenReturn(TEST_PURCHASABLE_ID);
        when(mockPurchasable.getName()).thenReturn(TEST_PURCHASABLE_NAME);

        when(orderPurchasable1.getPurchasable()).thenReturn(mockPurchasable);
        when(orderPurchasable1.getAmount()).thenReturn(1);

        OrderPurchasable orderPurchasable2 = mock(OrderPurchasable.class);
        when(orderPurchasable2.getPurchasable()).thenReturn(mockPurchasable);
        when(orderPurchasable2.getAmount()).thenReturn(2);

        when(orderPurchasablesRepository.findByOrder(testOrder)).thenReturn(List.of(orderPurchasable1));
        when(orderPurchasablesRepository.findByOrder(testOtherOrder)).thenReturn(List.of(orderPurchasable2));


        List<OrderDTO> orders = orderService.getOrders(TEST_EMPLOYEE_USERNAME, null);

        assertFalse(orders.isEmpty());
        assertEquals(2, orders.size());

        OrderDTO found = orders.get(0);
        assertEquals(TEST_ORDER_ID, found.id());
        assertEquals(OrderStatus.PENDING, found.state());
        assertEquals(testUserDTO, found.user());
        assertEquals(null, found.employee());
        assertEquals(TEST_TOTAL, found.total());
        assertEquals(null, found.acceptedAt());
        assertEquals(null, found.completedAt());

        found = orders.get(1);
        assertEquals(TEST_ORDER_ID + 1, found.id());
        assertEquals(OrderStatus.COMPLETED, found.state());
        assertEquals(testUserDTO, found.user());
        assertEquals(null, found.employee());
        assertEquals(TEST_TOTAL * 2, found.total());
        assertEquals(null, found.acceptedAt());
        assertEquals(null, found.completedAt());
    }

    @Test
    void testGetOrdersWithStatusWithoutOrdersEmployee() {

        List<OrderDTO> completedOrders = orderService.getOrders(TEST_EMPLOYEE_USERNAME, OrderStatus.COMPLETED);

        verify(orderRepository).findAllOrdersByStatus(OrderStatus.COMPLETED.toString());
        assertTrue(completedOrders.isEmpty());
        assertEquals(0, completedOrders.size());
    }


    @Test
    void testGetOrdersWithStatusWithoutOrdersUser() {
        when(orderRepository.findAll()).thenReturn(List.of(testOrder, testOtherOrder));
        when(orderRepository.findAllOrdersByStatus(OrderStatus.PENDING.toString())).thenReturn(List.of(testOrder, testOtherOrder));
        when(orderRepository.findAllOrdersByStatus(OrderStatus.COMPLETED.toString())).thenReturn(List.of());

        List<OrderDTO> completedOrders = orderService.getOrders(TEST_USERNAME, OrderStatus.COMPLETED);

        verify(orderRepository).findUserOrdersByStatus(OrderStatus.COMPLETED.toString(), TEST_USERNAME);
        assertTrue(completedOrders.isEmpty());
        assertEquals(0, completedOrders.size());
    }

    @Test
    void testCancelOrderSuccess() {
        Order testOrderToCancel = mock();
        Long anotherId = 12L;
        when(orderRepository.findById(anotherId)).thenReturn(Optional.of(testOrderToCancel));
        when(testOrderToCancel.getUsername()).thenReturn(TEST_USERNAME);
        when(testOrderToCancel.getPaymentMethod()).thenReturn(TEST_PAYMENT_METHOD);

        orderService.cancelOrder(anotherId);

        verify(orderRepository).findById(anotherId);
        verify(testOrderToCancel).cancel();
        verify(orderRepository).save(testOrderToCancel);
    }

    @Test
    void testCancelOrderNotFound() {
        Order testOrderToCancel = mock();
        Long anotherId = 12L;
        when(orderRepository.findById(anotherId)).thenReturn(Optional.empty());
        doNothing().when(testOrderToCancel).cancel();

        boolean exceptionThrown = false;
        try {
            orderService.cancelOrder(anotherId);
        } catch (OpenApiResourceNotFoundException e) {
            exceptionThrown = true;
            verify(orderRepository).findById(anotherId);
            verify(testOrderToCancel, never()).cancel();
            verify(orderRepository, never()).save(testOrderToCancel);
            return;
        }

        assertTrue(exceptionThrown);
    }

    @Test
    void testCreateOrderNotEnoughCredit() {
        testUser.setCredit(TEST_TOTAL * 0);

        assertThrows(NotEnoughCreditException.class, () -> orderService.createOrder(testOrderCreateDTO, TEST_USERNAME));

        verify(orderRepository, never()).save(any(Order.class));
        verify(orderPurchasablesRepository, never()).save(any(OrderPurchasable.class));
    }
}

