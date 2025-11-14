package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoApplyDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoShowDTO;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ActionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.ConditionFactory;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.OrderPreviewFactory;
import jakarta.transaction.Transactional;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PromoService {

    private final PromoRepository promoRepository;
    private final ConditionFactory conditionFactory;
    private final ActionFactory actionFactory;
    private final OrderPreviewFactory orderPreviewFactory;

    public PromoService(PromoRepository promoRepository, OrderPreviewFactory orderPreviewFactory, ConditionFactory conditionFactory, ActionFactory actionFactory) {
        this.promoRepository = promoRepository;
        this.orderPreviewFactory = orderPreviewFactory;
        this.conditionFactory = conditionFactory;
        this.actionFactory = actionFactory;
    }

    @Transactional
    public List<PromoShowDTO> getApplicablePromos(OrderCreateDTO data, String username) {
        List<PromoShowDTO> applicablePromos = new ArrayList<PromoShowDTO>();

        OrderPreview order = orderPreviewFactory.createFrom(data, username);
        List<Promo> promos = getAllActivePromos();

        for (Promo promo : promos) {
            if (promo.evaluate(order)) {
                PromoShowDTO dto = new PromoShowDTO(promo);
                applicablePromos.add(dto);
            }
        }
        return applicablePromos;
    }

    private List<Promo> getAllActivePromos() {
        return promoRepository.findAll()
                .stream()
                .filter(Promo::isActive)
                .toList();
    }

    @Transactional
    public OrderComparisonDTO applyPromos(PromoApplyDTO dto, String username) {
        OrderPreview order = orderPreviewFactory.createFrom(dto.order(), username);

        for (Long promoId : dto.promoIds()) {
            Promo promo = getPromoById(promoId);

            if (promo != null && promo.evaluate(order)) {
                promo.apply(order);
            }
        }
        return new OrderComparisonDTO(order);
    }

    private Promo getPromoById(Long promoId) {
        Optional<Promo> maybePromo = promoRepository.findById(promoId);

        if (cannotFindPromo(maybePromo)) {
            return null;
        }
        return maybePromo.get();
    }

    private boolean cannotFindPromo(Optional<Promo> maybePromo) {
        return maybePromo.isEmpty() || !maybePromo.get().isActive();
    }

    @Transactional
    public void createPromo(PromoCreateDTO data) {
        Promo promo = new Promo(data.name(), data.description());

        Condition rootCondition = conditionFactory.buildConditions(data.conditions());
        promo.setCondition(rootCondition);
        Action rootAction = actionFactory.buildActions(data.actions());
        promo.setAction(rootAction);

        promoRepository.save(promo);
    }

    @Transactional
    public void deletePromo(Long promoId) {
        if (!promoExists(promoId)) {
            throw new OpenApiResourceNotFoundException("Promo not found");
        }
        logicallyDeletePromo(promoId);
    }

    private boolean promoExists(Long promoId) {
        Optional<Promo> maybePromo = promoRepository.findById(promoId);

        return maybePromo.isPresent() && maybePromo.get().isActive();
    }

    private void logicallyDeletePromo(Long promoId) {
        promoRepository.findById(promoId)
                .map(promo -> {
                    promo.logicallyDelete();
                    return promo;
                })
                .map(promoRepository::save);
    }
}
