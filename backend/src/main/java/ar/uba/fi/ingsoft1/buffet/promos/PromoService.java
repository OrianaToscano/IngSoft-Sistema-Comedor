package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.*;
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
    private final AuthValidator authValidator;

    public PromoService(PromoRepository promoRepository, OrderPreviewFactory orderPreviewFactory, ConditionFactory conditionFactory, ActionFactory actionFactory, AuthValidator authValidator) {
        this.promoRepository = promoRepository;
        this.orderPreviewFactory = orderPreviewFactory;
        this.conditionFactory = conditionFactory;
        this.actionFactory = actionFactory;
        this.authValidator = authValidator;
    }

    @Transactional
    public List<PromoShowDTO> getApplicablePromos(OrderCreateDTO data, String username, String paymentMethod) {
        List<PromoShowDTO> applicablePromos = new ArrayList<PromoShowDTO>();

        OrderPreview order = orderPreviewFactory.createFrom(data, username, paymentMethod);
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
    public PromosAppliedResultDTO applyPromos(PromoApplyDTO dto, String username) {
        OrderPreview order = orderPreviewFactory.createFrom(dto.order(), username, dto.paymentMethod());

        List<Promo> promosNotApplied = new ArrayList<>();

        for (Long promoId : dto.promoIds()) {
            Promo promo = getPromoById(promoId);

            if (promo == null) continue;

            if (promo.evaluate(order)) {
                promo.apply(order);
            } else {
                promosNotApplied.add(promo);
            }
        }

        List<PromoShowDTO> promosNotAppliedDTOs = promosNotApplied
                .stream()
                .map(PromoShowDTO::new)
                .toList();
        OrderComparisonDTO comparisonDTO = new OrderComparisonDTO(order);
        return new PromosAppliedResultDTO(comparisonDTO, promosNotAppliedDTOs );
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

        Condition mainCondition = conditionFactory.buildConditions(data.conditions());
        promo.setCondition(mainCondition);
        Action mainAction = actionFactory.buildActions(data.actions());
        promo.setAction(mainAction);

        if (mainAction == null || mainCondition == null) {
            throw new IllegalArgumentException("A promo must have at leat one condition and one action");
        }

        promoRepository.save(promo);
    }

    @Transactional
    public void deletePromo(Long promoId) {
        if (!promoExists(promoId)) {
            throw new OpenApiResourceNotFoundException("Promo not found");
        }
        activateOrDeactivatePromo(promoId);
    }

    private boolean promoExists(Long promoId) {
        Optional<Promo> maybePromo = promoRepository.findById(promoId);

        return maybePromo.isPresent();
    }

    private void activateOrDeactivatePromo(Long promoId) {
        promoRepository.findById(promoId)
                .map(promo -> {
                    promo.switchActive();
                    return promo;
                })
                .map(promoRepository::save);
    }

    public List<PromoShowDTO> getPromos(String username) {
        String role = authValidator.getRole(username);

        if (SecurityConfig.ADMIN_ROLE.equals(role)) {
            return promoRepository.findAll().stream()
                    .map(PromoShowDTO::new)
                    .toList();
        }
        return getAllActivePromos().stream()
                .map(PromoShowDTO::new)
                .toList();
    }

}
