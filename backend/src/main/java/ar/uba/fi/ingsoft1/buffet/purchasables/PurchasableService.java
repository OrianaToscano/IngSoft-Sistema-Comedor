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
                .map(updateDTO::applyTo)
                .map(purchasableRepository::save)
                .map(PurchasableDTO::new);
    }

    public void deletePurchasable(long id) {
        Purchasable purchasable = purchasableRepository.findById(id).orElseThrow(() -> new PurchasableNotFoundException(":("));
        if (isProductDependentOnCombos(id)) {
            throw new PurchasableInUseException(":(");
        }
        purchasableRepository.delete(purchasable);
    }

    public List<Long> getProductDependentCombosIds(long id) {
        // TODO
        //  returns a list with the id of each combo that depends on the product of the given id
        return null;
    }

    private boolean isProductDependentOnCombos(long id) {
        // TODO
        //  checks if the product is dependent on any combo
        return false;
    }
}
