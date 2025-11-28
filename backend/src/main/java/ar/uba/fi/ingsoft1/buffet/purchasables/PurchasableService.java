package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import ar.uba.fi.ingsoft1.buffet.stock.StockPurchasableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PurchasableService {
    private final PurchasableRepository purchasableRepository;
    private final StockPurchasableService stockService;

    public List<PurchasableDTO> getPurchasables() {
        return purchasableRepository.findAll().stream()
                .filter(Purchasable::isActive)
                .map(this::getPurchasableWithAvailability)
                .toList();
    }

    public Optional<PurchasableDTO> getPurchasableById(long id) {
        Optional<Purchasable> maybePurchasable = purchasableRepository.findById(id);

        if (cannotFindPurchasable(maybePurchasable)) {
            throw new PurchasableNotFoundException();
        }

        return maybePurchasable.map(this::getPurchasableWithAvailability);
    }

    public PurchasableDTO createPurchasable(ComboCreateDTO data) {
        for (Long productId : data.products().keySet()) {
            Optional<Purchasable> maybePurchasable = purchasableRepository.findById(productId);
            if (cannotFindPurchasable(maybePurchasable)) {
                throw new IllegalArgumentException("Product with id " + productId + " does not exist");
            }
        }
        return getPurchasableWithAvailability(purchasableRepository.save(data.asCombo()));
    }

    public PurchasableDTO createPurchasable(ProductCreateDTO data) {
        return getPurchasableWithAvailability(purchasableRepository.save(data.asProduct()));
    }

    public Optional<PurchasableDTO> updatePurchasable(long id, PurchasableUpdateDTO updateDTO) {
        if (updateDTO.newPrice().isPresent() && updateDTO.newPrice().get() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }

        Optional<Purchasable> maybePurchasable = purchasableRepository.findById(id);

        if (cannotFindPurchasable(maybePurchasable)) {
            throw new PurchasableNotFoundException("Purchasable not found");
        }

        return maybePurchasable
                .map(purchasable -> {
                    updateDTO.newPrice().ifPresent(purchasable::setPrice);
                    return purchasable;
                })
                .map(purchasableRepository::save)
                .map(this::getPurchasableWithAvailability);
    }

    public void deletePurchasable(long id) {
        PurchasableDTO purchasableDTO = getPurchasableById(id).get();

        if (isProductDependentOnCombos(id)) {
            throw new PurchasableInUseException();
        }

        logicallyDeletePurchasable(purchasableDTO);
    }

    private boolean cannotFindPurchasable(Optional<Purchasable> purchasable) {
        return !(purchasable.isPresent() && purchasable.get().isActive());
    }

    private void logicallyDeletePurchasable(PurchasableDTO purchasableDTO) {
        purchasableRepository.findById(purchasableDTO.id())
                .map(purchasable -> {
                    purchasable.logicallyDelete();
                    return purchasable;
                })
                .map(purchasableRepository::save);
    }


    private boolean isProductDependentOnCombos(long productId) {
        return purchasableRepository.findAll().stream()
                .filter(p -> p instanceof Combo && p.isActive())                 // solo combos
                .map(p -> (Combo) p)                             // casteo a Combo
                .anyMatch(combo -> combo.getComponents().containsKey(productId));
    }

    public List<Long> getProductDependentCombosIds(long productId) {
        return purchasableRepository.findAll().stream()
                .filter(p -> p instanceof Combo && p.isActive())
                .map(p -> (Combo) p)
                .filter(combo -> combo.getComponents().containsKey(productId))
                .map(Combo::getId)
                .collect(Collectors.toList());
    }

    private PurchasableDTO getPurchasableWithAvailability(Purchasable purchasable) {
        int availabilityAmount = stockService.purchasableAvailabilityAmount(purchasable);
        return new PurchasableDTO(purchasable, availabilityAmount);
    }
}