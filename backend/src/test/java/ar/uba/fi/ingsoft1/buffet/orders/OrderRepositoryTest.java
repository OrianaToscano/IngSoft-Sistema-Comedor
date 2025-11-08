package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    private static final String TEST_USERNAME_1 = "testuser1";
    private static final String TEST_USERNAME_2 = "testuser2";
    private static final String TEST_EMPLOYEE_USERNAME = "testemployee";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_ROLE_USER = "USER";
    private static final String TEST_ROLE_EMPLOYEE = "EMPLOYEE";
    private static final String TEST_NAME = "Test";
    private static final String TEST_SURNAME = "User";
    private static final String TEST_EMAIL_1 = "test1@example.com";
    private static final String TEST_EMAIL_2 = "test2@example.com";
    private static final String TEST_EMPLOYEE_EMAIL = "employee@example.com";
    private static final Integer TEST_AGE = 25;
    private static final String TEST_GENDER = "male";
    private static final String TEST_ADDRESS = "Test Address 123";
    private static final Float TEST_PRICE_1 = 100.0f;
    private static final Float TEST_PRICE_2 = 150.0f;
    private static final Float TEST_PRICE_3 = 200.0f;

    private User testUser1;
    private User testUser2;
    private User testEmployee;
    private Order pendingOrder;
    private Order preparingOrderUser1;
    private Order completedOrder;
    private Order preparingOrderUser2;

    @BeforeEach
    void setUp() {
        testEntityManager.clear();
        initUsers();
        saveUsers();
        initOrders();
        saveOrders();
    }

    private void initUsers() {
        testUser1 = new User(TEST_USERNAME_1, TEST_PASSWORD, TEST_ROLE_USER, TEST_NAME, TEST_SURNAME,
                TEST_EMAIL_1, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        testUser2 = new User(TEST_USERNAME_2, TEST_PASSWORD, TEST_ROLE_USER, TEST_NAME, TEST_SURNAME,
                TEST_EMAIL_2, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        testEmployee = new User(TEST_EMPLOYEE_USERNAME, TEST_PASSWORD, TEST_ROLE_EMPLOYEE, TEST_NAME,
                TEST_SURNAME, TEST_EMPLOYEE_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
    }

    private void saveUsers() {
        userRepository.save(testUser1);
        userRepository.save(testUser2);
        userRepository.save(testEmployee);
    }

    private void initOrders() {
        pendingOrder = new Order(testUser1, TEST_PRICE_1);
        preparingOrderUser1 = new Order(testUser1, TEST_PRICE_2);
        completedOrder = new Order(testUser2, TEST_PRICE_3);
        preparingOrderUser2  = new Order(testUser2, TEST_PRICE_3*2);

        preparingOrderUser1.advanceToNextStep();
        preparingOrderUser1.setEmployee(testEmployee);

        preparingOrderUser2.advanceToNextStep();
        preparingOrderUser2.setEmployee(testEmployee);

        completedOrder.advanceToNextStep();
        completedOrder.setEmployee(testEmployee);
        completedOrder.advanceToNextStep();
    }

    private void saveOrders() {
        orderRepository.save(pendingOrder);
        orderRepository.save(preparingOrderUser1);
        orderRepository.save(completedOrder);
        orderRepository.save(preparingOrderUser2);
    }

    @Test
    void testSaveOrder() {
        Order newOrder = new Order(testUser1, 250.0f);

        Order saved = orderRepository.save(newOrder);

        Optional<Order> found = orderRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertTwoOrdersAreEqual(found.get(), newOrder);
    }

    @Test
    void testFindOrderById() {
        Optional<Order> found = orderRepository.findById(pendingOrder.getId());

        assertNotNull(found);
        assertTrue(found.isPresent());
        assertTwoOrdersAreEqual(found.get(), pendingOrder);
    }


    @Test
    void testFindUserOrdersByStatusWorks() {
        List<Order> userOrdersByStatus = orderRepository.findUserOrdersByStatus(OrderStatus.PENDING.toString(), testUser1.getUsername());

        assertEquals(1, userOrdersByStatus.size());
        assertTwoOrdersAreEqual(pendingOrder, userOrdersByStatus.get(0));
    }

    @Test
    void testFindUserOrdersByStatusDifferentUserCannotFindOrderFromAnotherUser() {
        List<Order> ordersFromUser1 = orderRepository.findUserOrdersByStatus(OrderStatus.PREPARING.toString(), testUser1.getUsername());
        List<Order> ordersFromUser2 = orderRepository.findUserOrdersByStatus(OrderStatus.PREPARING.toString(), testUser2.getUsername());

        assertEquals(1, ordersFromUser1.size());
        assertEquals(1, ordersFromUser2.size());
        assertTwoOrdersAreEqual(preparingOrderUser1, ordersFromUser1.get(0));
        assertTwoOrdersAreEqual(preparingOrderUser2, ordersFromUser2.get(0));

        assertEquals(preparingOrderUser1.getStatus(), preparingOrderUser2.getStatus());
    }


    @Test
    void testFindAllOrdersByStatus() {
        List<Order> allOrders = orderRepository.findAllOrdersByStatus(OrderStatus.PREPARING.toString());

        assertEquals(2, allOrders.size());
        List<Order> allExpectedOrders = List.of(preparingOrderUser1, preparingOrderUser2);

        int matches = 0;
        for (Order order : allOrders) {
            for (Order expectedOrder: allExpectedOrders) {
                if (order.getId() == expectedOrder.getId()) {
                    matches++;
                    assertTwoOrdersAreEqual(order, expectedOrder);
                }
            }
        }
        assertEquals(2, matches);
    }

    @Test
    void testFindAllOrdersByNullStatus() {
        List<Order> allOrders = orderRepository.findAllOrdersByStatus(null);

        assertEquals(4, allOrders.size());
        List<Order> allExpectedOrders = List.of(preparingOrderUser1, preparingOrderUser2, completedOrder, pendingOrder);

        int matches = 0;
        for (Order order : allOrders) {
            for (Order expectedOrder: allExpectedOrders) {
                if (order.getId() == expectedOrder.getId()) {
                    matches++;
                    assertTwoOrdersAreEqual(order, expectedOrder);
                }
            }
        }
        assertEquals(4, matches);
    }

    @Test
    void testDeleteOrder() {
        orderRepository.delete(pendingOrder);
        Optional<Order> found = orderRepository.findById(pendingOrder.getId());
        assertFalse(found.isPresent());
    }

    private void assertTwoOrdersAreEqual(Order order, Order otherOrder) {
        assertTwoUsersAreEqual(order.getUser(), otherOrder.getUser());

        assertEquals(order.getFinalPrice(), otherOrder.getFinalPrice());
        assertEquals(order.getId(), otherOrder.getId());
        assertEquals(order.getEmployee(), otherOrder.getEmployee());
        assertEquals(order.getStatus(), otherOrder.getStatus());
        assertEquals(order.getAcceptedAt(), otherOrder.getAcceptedAt());
        assertEquals(order.getCompletedAt(), otherOrder.getCompletedAt());
    }

    private void assertTwoUsersAreEqual(User user, User anotherUser) {
        assertEquals(user.getUsername(), anotherUser.getUsername());
        assertEquals(user.getPassword(), anotherUser.getPassword());
        assertEquals(user.getRole(), anotherUser.getRole());
        assertEquals(user.getName(), anotherUser.getName());
        assertEquals(user.getSurname(), anotherUser.getSurname());
        assertEquals(user.getEmail(), anotherUser.getEmail());
        assertEquals(user.getAge(), anotherUser.getAge());
        assertEquals(user.getAddress(), anotherUser.getAddress());
        assertEquals(user.getPhotoUrl(), anotherUser.getPhotoUrl());
        assertEquals(user.getCredit(), anotherUser.getCredit());
    }
}