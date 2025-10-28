package ar.uba.fi.ingsoft1.buffet.orders;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.purchasables.OrderCreationResult;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.PurchasableItem;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    private ResponseEntity<JsonResponse> notEnoughStockResponse(List<PurchasableItem> purchasables) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Not enough stock");
        response.buildField("filteredPurchasables", purchasables);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
}
