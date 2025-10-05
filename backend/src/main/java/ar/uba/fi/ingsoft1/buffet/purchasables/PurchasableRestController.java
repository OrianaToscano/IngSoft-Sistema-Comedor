package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/purchasables")
@Validated
@RequiredArgsConstructor
public class PurchasableRestController {

    private final PurchasableService purchasableService;

    // list Purchasables
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PurchasableDTO> listPurchasables() {
        return purchasableService.getPurchasables();
    }

    // Get purchasable by id
    @GetMapping("/{purchasableId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<PurchasableDTO> getPurchasableById(
            @PathVariable long pruchasableId
    ) {
        return purchasableService.getPurchasableById(pruchasableId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }


    // add new purchasables
    // add new product
    @PostMapping("/product")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchasableDTO addNewPurchasable(
            @NonNull @RequestBody ProductCreateDTO data
    ) {
        return null;
    }

    // add new combo
    @PostMapping("/combo")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchasableDTO addNewPurchasable(
            @NonNull @RequestBody ComboCreateDTO data
    ) {
        return null;
    }

    // remove purchasable
    // considerar el try para catchear el PurchasableNotFoundException y poder devolver 404 para q front sepa q a donde redirigir
    @DeleteMapping("/{purchasableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePurchasable(
            @PathVariable long pruchasableId
    ) {
        return;
    }

    // update purchasable price
    @PatchMapping("/{purchasableId}")
    @ResponseStatus(HttpStatus.OK)
    public PurchasableDTO updatePurchasable(
            @NonNull @RequestBody PurchasableUpdateDTO data
    ) {
        return null;
    }
}
