package ar.uba.fi.ingsoft1.buffet.purchasables;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableInUseException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.purchasables.combos.ComboCreateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableUpdateDTO;
import ar.uba.fi.ingsoft1.buffet.purchasables.products.ProductCreateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class PurchasableService {
    private final PurchasableRepository purchasableRepository;

    public List<PurchasableDTO> getPurchasables() {
        return purchasableRepository.findAll().stream()
                .map(PurchasableDTO::new)
                .toList();
    }

    public Optional<PurchasableDTO> getPurchasableById(long id) {
        return purchasableRepository.findById(id).map(PurchasableDTO::new);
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
        Purchasable purchasable = purchasableRepository.findById(id).orElseThrow(() -> new PurchasableNotFoundException(":("));
        if (purchasable.hasActiveRelationships()) {
            throw new PurchasableInUseException(":(");
        }
        purchasableRepository.delete(purchasable);
    }
}
