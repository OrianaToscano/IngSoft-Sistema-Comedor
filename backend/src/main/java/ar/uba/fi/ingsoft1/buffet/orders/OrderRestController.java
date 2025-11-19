package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughCreditException;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderCreationResult;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<JsonResponse> makeNewOrder(
            @NonNull @RequestBody OrderCreateDTO data
    ) {
        try {
            String username = getUsernameFromContext();
            return createOrder(data, username);
        } catch (NotEnoughCreditException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Balance is not enoguh to pay order");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<JsonResponse> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Order canceled successfully.");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    public ResponseEntity<JsonResponse> getOrders(@RequestParam(required = false) String state) {
        try {
            OrderStatus status = state != null ? OrderStatus.valueOf(state.toUpperCase()) : null;
            String username = getUsernameFromContext();

            List<OrderDTO> orders = orderService.getOrders(username, status);

            JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(orders);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid order status: " + state);
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<JsonResponse> getOrder(
            @PathVariable Long orderId) {
        OrderDTO order = orderService.getOrderById(orderId);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(order);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{orderId}")
    public ResponseEntity<JsonResponse> updateOder(
            @PathVariable Long orderId
    ) {
        String username = getUsernameFromContext();

        try {
            orderService.updateOrderToNextStep(orderId, username);
        } catch (NotEnoughStockException e) {
            orderService.cancelOrder(orderId);
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Not enough stock to prepare the order");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Order updated successfully.");
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<JsonResponse> createOrder(OrderCreateDTO data, String username) {
        OrderCreationResult result = orderService.createOrder(data, username);

        if (result.failed()) {
            return badCreationResponse(result.message(), result.filteredPurchasables());
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse(result.message());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private ResponseEntity<JsonResponse> badCreationResponse(String message, List<PurchasableItem> purchasables) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse(message);
        response.buildField("filteredPurchasables", purchasables);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    private String getUsernameFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails details = (JwtUserDetails) authentication.getPrincipal();

        return details.username();
    }
}
