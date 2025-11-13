package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.AndAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.AndCondition;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoApplyDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.Purchasable;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableService;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PromoService {

    private final PromoRepository promoRepository;
    private final ConditionMapper conditionMapper;
    private final ActionMapper actionMapper;
    private final PurchasableService purchasableService;

    public PromoService(PromoRepository promoRepository, ConditionMapper conditionMapper, ActionMapper actionMapper, PurchasableService purchasableService) {
        this.promoRepository = promoRepository;
        this.conditionMapper = conditionMapper;
        this.actionMapper = actionMapper;
        this.purchasableService = purchasableService;
    }


    // TODO hacer el PUT de lado de service
    @Transactional
    public OrderCreateDTO applyPromos(PromoApplyDTO dto) {
        OrderPreview order = buildPreviewFrom(dto.order());
        for (Long promoId : dto.promoIds()) {
            Promo promo = getPromoById(promoId);

            if (promo != null && promo.evaluate(order)) {
                promo.apply(order);
            }
        }

        return order.toOrderDTO();
    }

    private OrderPreview buildPreviewFrom(OrderCreateDTO order) {
        // TODO verificar que no da problemas que el DTO q recibe es NonNull

        List<Long> purchasableIds = order.purchasables().stream()
                .map(purchasableItem -> purchasableItem.id())
                .distinct()
                .collect(Collectors.toList());

        Map<Long, PurchasableDTO> purchasablesById = purchasableService.getPurchasables()
                .stream()
                .filter(purchasableDTO -> purchasableIds.contains(purchasableDTO.id()))
                .collect(Collectors.toMap(purchasableDTO -> purchasableDTO.id(), Function.identity()));

        OrderPreview preview = new OrderPreview(order);

        for (PurchasableItem purchasableItem : order.purchasables()) {
            PurchasableDTO dto = purchasablesById.get(purchasableItem.id());
            Float price = dto.price();
            for (int i = 0; i < purchasableItem.amount(); i++) {
                preview.addItem(new OrderPreviewItem(dto, price));
            }

        }

        // TODO falta cargarle mail, rol, paymentMethod

        return preview;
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

        Condition rootCondition = buildBinaryAndConditionTree(data.conditions());
        promo.setCondition(rootCondition);

        Action rootAction = buildBinaryAndActionTree(data.actions());
        promo.setAction(rootAction);

        promoRepository.save(promo);
    }

    private Condition buildBinaryAndConditionTree(List<ConditionDTO> conditions) {
        if (conditions == null || conditions.isEmpty()) return null;
        if (conditions.size() == 1) {
            return conditionMapper.toEntity(conditions.get(0));
        }

        Condition accumulator = conditionMapper.toEntity(conditions.get(0));

        // generates AND(AND(cond[0], cond[1]), cond[2]) and so on
        for (int i = 1; i < conditions.size(); i++) {
            Condition next = conditionMapper.toEntity(conditions.get(i));
            AndCondition and = new AndCondition();
            and.setLeft(accumulator);
            and.setRight(next);
            accumulator = and;
        }
        return accumulator;
    }

    private Action buildBinaryAndActionTree(List<ActionDTO> actions) {
        if (actions == null || actions.isEmpty()) return null;
        if (actions.size() == 1) {
            return actionMapper.toEntity(actions.get(0));
        }

        Action accumulator = actionMapper.toEntity(actions.get(0));

        // generates AND(AND(action[0], action[1]), action[2]) and so on
        for (int i = 1; i < actions.size(); i++) {
            Action next = actionMapper.toEntity(actions.get(i));
            AndAction and = new AndAction();
            and.setLeft(accumulator);
            and.setRight(next);
            accumulator = and;
        }
        return accumulator;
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
