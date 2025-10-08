package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.api.response.ApiResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.Field;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateRequest;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/purchasables")
@RequiredArgsConstructor
public class PurchasableRestController {

    private final PurchasableService purchasableService;

    // list Purchasables
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> listPurchasables() {
        List<PurchasableDTO> purchasableDTOS = purchasableService.getPurchasables();
        ApiResponse response = createSuccessfulResponseWithResults(purchasableDTOS);
        return ResponseEntity.ok().body(response.getResponse());
    }

    // Get purchasable by id
    @GetMapping("/{purchasableId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> getPurchasableById(
            @PathVariable long purchasableId
    ) {
        Optional<PurchasableDTO> purchasableDTOContainer = purchasableService.getPurchasableById(purchasableId);

        if (purchasableDTOContainer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ApiResponse response = createSuccessfulResponseWithResults(List.of(purchasableDTOContainer));
        return ResponseEntity.ok().body(response.getResponse());
    }

    // add new purchasables
    // add new product
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Map<String, Object>> addNewPurchasable(
            @NonNull @RequestBody ProductCreateRequest data
    ) {
        ProductCreateDTO productDTO = formatPurchasableCreateRequestDataToDTO(data);
        PurchasableDTO savedProduct = purchasableService.createPurchasable(productDTO);

        URI locationHeader = URI.create("/purchasables/" + savedProduct.id());
        ApiResponse response = createSuccessfulResponse("Product created successfully.");

        return ResponseEntity.created(locationHeader).body(response.getResponse());
    }

    // add new combo
    @PostMapping("/combos")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Map<String, Object>> addNewPurchasable(
            @NonNull @RequestBody ComboCreateRequest data
    ) {
        ComboCreateDTO comboDTO = formatPurchasableCreateRequestDataToDTO(data);
        PurchasableDTO savedCombo = purchasableService.createPurchasable(comboDTO);

        URI locationHeader = URI.create("/purchasables/" + savedCombo.id());
        ApiResponse response = createSuccessfulResponse("Combo created successfully.");

        return ResponseEntity.created(locationHeader).body(response.getResponse());
    }

    // remove purchasable
    // considerar el try para catchear el PurchasableNotFoundException y poder devolver 404 para q front sepa q a donde redirigir

    @DeleteMapping("/{purchasableId}")
    public ResponseEntity<Map<String, Object>> deletePurchasable(@PathVariable long purchasableId) {
        try {
            purchasableService.deletePurchasable(purchasableId);
            return ResponseEntity.noContent().build();
        } catch (PurchasableNotFoundException e) {
            Map<String, Object> body = Map.of(
                    "message", "Purchasable not found",
                    "success", false
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
        } catch (PurchasableInUseException e) {
            Map<String, Object> body = Map.of(
                    "message", "Purchasable is in use and cannot be deleted",
                    "success", false
            );
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
    }

    // update purchasable price
    @PatchMapping("/{purchasableId}")
    @ResponseStatus(HttpStatus.OK)
    public PurchasableDTO updatePurchasable(
            @PathVariable long purchasableId,
            @NonNull @RequestBody PurchasableUpdateDTO data
    ) {
        return null;
    }

    private ComboCreateDTO formatPurchasableCreateRequestDataToDTO(ComboCreateRequest comboData) {
        Map<Long, Integer> productsAmount = comboData.formatProductsAmount();

        return new ComboCreateDTO(comboData.name(), comboData.description(), comboData.category(), comboData.price(), productsAmount);
    }

    private ProductCreateDTO formatPurchasableCreateRequestDataToDTO(ProductCreateRequest productData) {
        Map<Long, Integer> ingredientsAmount = productData.formatIngredientsAmount();

        return new ProductCreateDTO(productData.name(), productData.description(), productData.category(), productData.price(), ingredientsAmount);
    }

    private ApiResponse createSuccessfulResponse(String message) {
        List<Field> responseFields = List.of(
                new Field("message", message),
                new Field("success", true)
        );

        return new ApiResponse(responseFields);
    }

    private ApiResponse createSuccessfulResponseWithResults(Object results) {
        List<Field> responseFields = List.of(
                new Field("results", results),
                new Field("success", true)
        );
        return new ApiResponse(responseFields);
    }
}
