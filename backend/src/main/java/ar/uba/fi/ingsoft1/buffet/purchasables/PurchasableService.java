package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.Combo;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PurchasableService {
    private final PurchasableRepository purchasableRepository;

    public List<PurchasableDTO> getPurchasables() {
        return purchasableRepository.findAll().stream()
                .filter(Purchasable::isActive)
                .map(PurchasableDTO::new)
                .toList();
    }

    public Optional<PurchasableDTO> getPurchasableById(long id) {
        Optional<Purchasable> purchasable = purchasableRepository.findById(id);

        if (cannotFindPurchasable(purchasable)) {
            throw new PurchasableNotFoundException();
        }

        return purchasable.map(PurchasableDTO::new);
    }

    public PurchasableDTO createPurchasable(ComboCreateDTO data) {
        return new PurchasableDTO(purchasableRepository.save(data.asCombo()));
    }

    public PurchasableDTO createPurchasable(ProductCreateDTO data) {
        return new PurchasableDTO(purchasableRepository.save(data.asProduct()));
    }

    public Optional<PurchasableDTO> updatePurchasable(long id, PurchasableUpdateDTO updateDTO) {
        return purchasableRepository.findById(id)
                .map(purchasable -> {
                    updateDTO.newPrice().ifPresent(price -> {
                        if (price < 0) {
                            throw new IllegalArgumentException("El precio no puede ser negativo");
                        }
                        purchasable.setPrice(price);
                    });
                    return purchasable;
                })
                .map(purchasableRepository::save)
                .map(PurchasableDTO::new);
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
                .map( purchasable -> {
                    purchasable.logicallyDelete();
                    return purchasable;
                })
                .map(purchasableRepository::save);
    }


    private boolean isProductDependentOnCombos(long productId) {
        return purchasableRepository.findAll().stream()
                .filter(p -> p instanceof Combo)                 // solo combos
                .map(p -> (Combo) p)                             // casteo a Combo
                .anyMatch(combo -> combo.getComponents().containsKey(productId));
    }

    public List<Long> getProductDependentCombosIds(long productId) {
        return purchasableRepository.findAll().stream()
                .filter(p -> p instanceof Combo)
                .map(p -> (Combo) p)
                .filter(combo -> combo.getComponents().containsKey(productId))
                .map(Combo::getId)
                .collect(Collectors.toList());
    }

}