package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateRequest;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateRequest;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.OpenApiResourceNotFoundException;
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
    public ResponseEntity<JsonResponse> listPurchasables() {
        List<PurchasableDTO> purchasableDTOS = purchasableService.getPurchasables();
        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(purchasableDTOS);
        return ResponseEntity.ok().body(response);
    }

    // Get purchasable by id
    @GetMapping("/{purchasableId}")
    public ResponseEntity<JsonResponse> getPurchasableById(
            @PathVariable long purchasableId
    ) {
        Optional<PurchasableDTO> purchasableDTOContainer = purchasableService.getPurchasableById(purchasableId);

        if (purchasableDTOContainer.isEmpty()) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Purchasable not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(List.of(purchasableDTOContainer.get()));
        return ResponseEntity.ok().body(response);
    }

    // add new product
    @PostMapping("/products")
    public ResponseEntity<JsonResponse> addNewPurchasable(
            @NonNull @RequestBody ProductCreateRequest data
    ) {
        ProductCreateDTO productDTO = formatPurchasableCreateRequestDataToDTO(data);
        PurchasableDTO savedProduct = purchasableService.createPurchasable(productDTO);

        URI locationHeader = URI.create("/purchasables/" + savedProduct.id());
        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Product created successfully.");

        return ResponseEntity.created(locationHeader).body(response);
    }

    // add new combo
    @PostMapping("/combos")
    public ResponseEntity<JsonResponse> addNewPurchasable(
            @NonNull @RequestBody ComboCreateRequest data
    ) {
        ComboCreateDTO comboDTO = formatPurchasableCreateRequestDataToDTO(data);
        PurchasableDTO savedCombo = purchasableService.createPurchasable(comboDTO);

        URI locationHeader = URI.create("/purchasables/" + savedCombo.id());
        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Combo created successfully.");

        return ResponseEntity.created(locationHeader).body(response);
    }

    // remove purchasable
    @DeleteMapping("/{purchasableId}")
    public ResponseEntity<JsonResponse> deletePurchasable(@PathVariable long purchasableId) {
        try {
            purchasableService.deletePurchasable(purchasableId);
        } catch (PurchasableInUseException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Cannot delete Product because it is used in Combos");
            response.buildField("dependentCombosIds", purchasableService.getProductDependentCombosIds(purchasableId));
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (PurchasableNotFoundException e) {
            throw new OpenApiResourceNotFoundException(e.getMessage());
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Purchasable deleted successfully");
        return ResponseEntity.ok().body(response);
    }

    // update purchasable price
    @PatchMapping("/{purchasableId}")
    public ResponseEntity<JsonResponse> updatePurchasablePrice(
            @PathVariable long purchasableId,
            @Valid @RequestBody PurchasableUpdateDTO updateDTO
    ) {
        try{
            Optional<PurchasableDTO> updatedPurchasable = purchasableService.updatePurchasable(purchasableId, updateDTO);

            if (updatedPurchasable.isEmpty()) {
                JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Purchasable not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Price updated successfully");
            return ResponseEntity.ok().body(response);

        }catch (IllegalArgumentException e){
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Price must be equal or greater than zero.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }

    // helpers to format create requests to DTOs
    private ComboCreateDTO formatPurchasableCreateRequestDataToDTO(ComboCreateRequest comboData) {
        Map<Long, Integer> productsAmount = comboData.formatProductsAmount();
        return new ComboCreateDTO(comboData.name(), comboData.description(), comboData.category(), comboData.price(), comboData.photoUrl(), productsAmount);
    }

    private ProductCreateDTO formatPurchasableCreateRequestDataToDTO(ProductCreateRequest productData) {
        Map<Long, Integer> ingredientsAmount = productData.formatIngredientsAmount();
        return new ProductCreateDTO(productData.name(), productData.description(), productData.category(), productData.price(),productData.photoUrl(), ingredientsAmount);
    }
}