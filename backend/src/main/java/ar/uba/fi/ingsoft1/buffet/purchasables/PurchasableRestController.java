package ar.uba.fi.ingsoft1.buffet.purchasables;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
