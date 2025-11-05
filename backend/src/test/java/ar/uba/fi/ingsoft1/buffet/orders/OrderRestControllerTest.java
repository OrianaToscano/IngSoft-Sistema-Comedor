package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderUserDTO;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderCreationResult;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderPurchasablesRepository;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderRestController.class)
@Import({SecurityConfig.class})
public class OrderRestControllerTest {

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_NAME = "john";
    private static final String TEST_SURNAME = "johnson";
    private static final Float TEST_TOTAL = 100.0f;
    private static final Long TEST_ORDER_ID = 1L;
    private static final Long TEST_NON_EXISTENT_ORDER_ID = 19L;
    private static final String TEST_EMPLOYEE = "employee1";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private OrderPurchasablesRepository orderPurchasablesRepository;

    private List<PurchasableItem> testPurchasableItems;

    @BeforeEach
    void setup() {
        testPurchasableItems = List.of(
                new PurchasableItem(1L, "Product 1", 2),
                new PurchasableItem(2L, "Product 2", 1)
        );

        doNothing().when(orderService).cancelOrder(TEST_ORDER_ID);
        doThrow(new OpenApiResourceNotFoundException("Order not found")).when(orderService).cancelOrder(TEST_NON_EXISTENT_ORDER_ID);
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testMakeNewOrderSuccess() throws Exception {
        OrderCreationResult successResult = OrderCreationResult.createSuccess();
        when(orderService.createOrder(any(OrderCreateDTO.class))).thenReturn(successResult);

        String body = generatePostOrderBody();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Order created successfully."));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testMakeNewOrderNotEnoughStock() throws Exception {
        OrderCreationResult failureResult = OrderCreationResult.createFailure("Not enough stock", testPurchasableItems);
        when(orderService.createOrder(any(OrderCreateDTO.class))).thenReturn(failureResult);

        String body = generatePostOrderBody();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Not enough stock"))
                .andExpect(jsonPath("$.filteredPurchasables").isArray())
                .andExpect(jsonPath("$.filteredPurchasables[0].id").value(testPurchasableItems.get(0).id()))
                .andExpect(jsonPath("$.filteredPurchasables[0].name").value(testPurchasableItems.get(0).name()))
                .andExpect(jsonPath("$.filteredPurchasables[0].amount").value(testPurchasableItems.get(0).amount()))
                .andExpect(jsonPath("$.filteredPurchasables[1].id").value(testPurchasableItems.get(1).id()))
                .andExpect(jsonPath("$.filteredPurchasables[1].name").value(testPurchasableItems.get(1).name()))
                .andExpect(jsonPath("$.filteredPurchasables[1].amount").value(testPurchasableItems.get(1).amount()));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testCancelOrderSuccess() throws Exception {

        mockMvc.perform(delete("/orders/" + TEST_ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Order canceled successfully."));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testCancelOrderWithNonExistentId() throws Exception {

        mockMvc.perform(delete("/orders/" + TEST_NON_EXISTENT_ORDER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The requested resource was not found."));
    }

    private void mockServiceGetOrders() {
        OrderDTO orderDTO1 = mock(OrderDTO.class);
        when(orderDTO1.id()).thenReturn(TEST_ORDER_ID);
        when(orderDTO1.state()).thenReturn(OrderStatus.PENDING);
        when(orderDTO1.total()).thenReturn(TEST_TOTAL);

        OrderDTO orderDTO2 = mock(OrderDTO.class);
        when(orderDTO2.id()).thenReturn(TEST_ORDER_ID + 1);
        when(orderDTO2.state()).thenReturn(OrderStatus.PREPARING);
        when(orderDTO2.total()).thenReturn(TEST_TOTAL * 2);

        OrderUserDTO orderUserDTO = mock(OrderUserDTO.class);
        when(orderUserDTO.username()).thenReturn(TEST_USERNAME);
        when(orderUserDTO.name()).thenReturn(TEST_NAME);
        when(orderUserDTO.surname()).thenReturn(TEST_SURNAME);

        when(orderDTO1.user()).thenReturn(orderUserDTO);
        when(orderDTO2.user()).thenReturn(orderUserDTO);

        when(orderService.getOrders(TEST_EMPLOYEE, OrderStatus.PENDING)).thenReturn(List.of(orderDTO1));
        when(orderService.getOrderById(TEST_ORDER_ID)).thenReturn(orderDTO1);
        when(orderService.getOrders(TEST_EMPLOYEE, null)).thenReturn(List.of(orderDTO1, orderDTO2));
    }

//    @Test
//    @WithMockUser(roles = {"USER"})
//    void testGetOrdersWithState() throws Exception {
//        jwtSetUpUser(TEST_EMPLOYEE);
//
//        mockServiceGetOrders();
//
//        String requestedState = "pending";
//
//        mockMvc.perform(get("/orders").param("state", requestedState))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.results.length()").value(1))
//                .andExpect(jsonPath("$.results[0].state").value(requestedState.toUpperCase()))
//                .andExpect(jsonPath("$.results[0].id").value(TEST_ORDER_ID))
//                .andExpect(jsonPath("$.results[0].total").value(TEST_TOTAL))
//                .andExpect(jsonPath("$.results[0].user.username").value(TEST_USERNAME))
//                .andExpect(jsonPath("$.results[0].user.name").value(TEST_NAME))
//                .andExpect(jsonPath("$.results[0].user.surname").value(TEST_SURNAME));
//    }

//    @Test
//    @WithMockUser(roles = {"EMPLOYEE"})
//    void testGetOrderWithInvalidStatus() throws Exception {
//        mockServiceGetOrders();
//
//        String invalidState = "INVALID_STATE";
//
//        mockMvc.perform(get("/orders").param("state", invalidState))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.success").value(false))
//                .andExpect(jsonPath("$.message").value("Invalid order status: " + invalidState));
//    }

//    @Test
//    @WithMockUser(roles = {"EMPLOYEE"})
//    void testGetOrderWithNullState() throws Exception {
//        jwtSetUpUser(TEST_EMPLOYEE);
//        mockServiceGetOrders();
//
//        mockMvc.perform(get("/orders"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.results.length()").value(2))
//                .andExpect(jsonPath("$.results[0].state").value(OrderStatus.PENDING.toString()))
//                .andExpect(jsonPath("$.results[0].id").value(TEST_ORDER_ID))
//                .andExpect(jsonPath("$.results[0].total").value(TEST_TOTAL))
//                .andExpect(jsonPath("$.results[0].user.username").value(TEST_USERNAME))
//                .andExpect(jsonPath("$.results[0].user.name").value(TEST_NAME))
//                .andExpect(jsonPath("$.results[0].user.surname").value(TEST_SURNAME))
//                .andExpect(jsonPath("$.results[1].state").value(OrderStatus.PREPARING.toString()))
//                .andExpect(jsonPath("$.results[1].id").value(TEST_ORDER_ID + 1))
//                .andExpect(jsonPath("$.results[1].total").value(TEST_TOTAL * 2))
//                .andExpect(jsonPath("$.results[1].user.username").value(TEST_USERNAME))
//                .andExpect(jsonPath("$.results[1].user.name").value(TEST_NAME))
//                .andExpect(jsonPath("$.results[1].user.surname").value(TEST_SURNAME));
//    }


//    @Test
//    @WithMockUser(roles = {"EMPLOYEE"})
//    void testGetOrderById() throws Exception {
//        mockServiceGetOrders();
//
//        mockMvc.perform(get("/orders/" + TEST_ORDER_ID))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.results.state").value("PENDING"))
//                .andExpect(jsonPath("$.results.id").value(TEST_ORDER_ID))
//                .andExpect(jsonPath("$.results.total").value(TEST_TOTAL))
//                .andExpect(jsonPath("$.results.user.username").value(TEST_USERNAME))
//                .andExpect(jsonPath("$.results.user.name").value(TEST_NAME))
//                .andExpect(jsonPath("$.results.user.surname").value(TEST_SURNAME));
//    }

    @Test
    void updateOrderWorks() throws Exception {
        jwtSetUpUser(TEST_EMPLOYEE);

        mockMvc.perform(patch("/orders/" + TEST_ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Order updated successfully."));

        verify(orderService).updateOrderToNextStep(TEST_ORDER_ID, TEST_EMPLOYEE);
        verify(orderService, never()).cancelOrder(TEST_ORDER_ID);
    }

    @Test
    void testPatchOrderNotEnoughStock() throws Exception {
        doThrow(new NotEnoughStockException()).when(orderService).updateOrderToNextStep(any(Long.class), any(String.class));

        jwtSetUpUser(TEST_EMPLOYEE);

        mockMvc.perform(patch("/orders/" + TEST_ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Not enough stock to prepare the order"));

        verify(orderService).updateOrderToNextStep(TEST_ORDER_ID, TEST_EMPLOYEE);
        verify(orderService).cancelOrder(TEST_ORDER_ID);
    }

    private String generatePostOrderBody() {
        return """
                {
                    "purchasables": [
                        {
                            "id": 1,
                            "name": "Product 1",
                            "amount": 2
                        },
                        {
                            "id": 2,
                            "name": "Product 2",
                            "amount": 1
                        }
                    ],
                    "total": 100.0,
                    "username": "testuser"
                }
                """;
    }

    private void jwtSetUpUser(String username) {
        JwtUserDetails principal = Mockito.mock(JwtUserDetails.class);

        Mockito.when(principal.username()).thenReturn(username);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
