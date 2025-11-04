package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotAuthorizedException;
import ar.uba.fi.ingsoft1.buffet.common.exception.NotEnoughStockException;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderCreationResult;
import ar.uba.fi.ingsoft1.buffet.orders.states.OrderStatus;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.user.User;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.security.SecurityConfig;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.naming.NoPermissionException;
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
        OrderCreationResult result = orderService.createOrder(data);

        if (result.failed()) {
            return notEnoughStockResponse(result.filteredPurchasables());
        }
        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Order created successfully.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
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

    @PatchMapping("/{orderId}")
    public ResponseEntity<JsonResponse> updateOder(
            @PathVariable Long orderId
    ) {
        String username = getUsernameFromContext();

        try {
            orderService.updateOrderToNextStep(orderId, username);
        } catch (NotEnoughStockException _) {

            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Not enough stock to prepare the order");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);

        } catch (NotAuthorizedException _) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("User is NOT authorized to update this order");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

        } catch (NoPermissionException _) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Employee requesting update did not accept this order");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Order updated successfully.");
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<JsonResponse> notEnoughStockResponse(List<PurchasableItem> purchasables) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Not enough stock");
        response.buildField("filteredPurchasables", purchasables);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    private String getUsernameFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails details = (JwtUserDetails) authentication.getPrincipal();

        return details.username();
    }
}
