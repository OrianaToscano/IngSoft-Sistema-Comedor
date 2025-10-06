package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/purchasables")
@Validated
@RequiredArgsConstructor
public class PurchasableRestController {

    private final PurchasableService purchasableService;

    // list Purchasables
    //@GetMapping

    // Get purchasable by id
    //@GetMapping("/{purchasableId}")

    // add new purchasable
    //@PostMapping

    // remove purchasable
    // considerar el try para catchear el PurchasableNotFoundException y poder devolver 404 para q front sepa q a donde redirigir
    //@DeleteMapping("/{purchasableId}")

    // update purchasable price
    //@PatchMapping("/{purchasableId}")
    @PatchMapping("/{purchasableId}")
    public ResponseEntity<PurchasableDTO> updatePurchasablePrice(
            @PathVariable Long purchasableId,
            @RequestBody PurchasableUpdateDTO updateDTO
    ) {
        Optional<PurchasableDTO> updatedPurchasable = purchasableService.updatePurchasable(purchasableId, updateDTO);

        return updatedPurchasable
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
