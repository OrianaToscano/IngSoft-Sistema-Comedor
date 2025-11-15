package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoApplyDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoShowDTO;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promos")
@RequiredArgsConstructor
public class PromoRestController {

    private final PromoService promoService;

    @PostMapping
    public ResponseEntity<JsonResponse> createPromo(
            @Valid @RequestBody PromoCreateDTO data
            ) {
        promoService.createPromo(data);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Promo created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{promoId}")
    public ResponseEntity<JsonResponse> deletePromo(
            @PathVariable long promoId
    ) {
        promoService.deletePromo(promoId);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Promo deleted successfully");
        return ResponseEntity.ok().body(response);
    }

    @PutMapping
    public ResponseEntity<JsonResponse> applyPromo(
            @NonNull @RequestBody PromoApplyDTO data
    ) {
        String username = getUsernameFromContext();
        OrderComparisonDTO order = promoService.applyPromos(data, username);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(order);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/applicables")
    public ResponseEntity<JsonResponse> getApplicablePromos(
            @NonNull @RequestBody OrderCreateDTO data,
            @NonNull @RequestBody String paymentMethod
    ) {
        String username = getUsernameFromContext();
        List<PromoShowDTO> promosApplicables = promoService.getApplicablePromos(data, username, paymentMethod);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(promosApplicables);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<JsonResponse> getPublicPromos() {
        List<PromoShowDTO> promos = promoService.getPromos(null);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(promos);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin")
    public ResponseEntity<JsonResponse> getPromos() {
        String username = getUsernameFromContext();

        List<PromoShowDTO> promos = promoService.getPromos(username);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(promos);
        return ResponseEntity.ok(response);
    }


    private String getUsernameFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails details = (JwtUserDetails) authentication.getPrincipal();

        return details.username();
    }
}
