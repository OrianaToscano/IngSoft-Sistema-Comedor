package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountAction;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.discount.total.TotalDiscountActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.AndCondition;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import jakarta.transaction.Transactional;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PromoService {

    private final PromoRepository promoRepository;
    private final ConditionMapper conditionMapper;
    // TODO implementarlo:
    //    private final ActionMapper actionMapper;

    public PromoService(PromoRepository promoRepository, ConditionMapper conditionMapper, ActionMapper actionMapper) {
        this.promoRepository = promoRepository;
        this.conditionMapper = conditionMapper;
//        this.actionMapper = actionMapper;
    }

    @Transactional
    public void createPromo(PromoCreateDTO data) {

        Promo promo = new Promo(data.name(), data.description());

        Condition rootCondition = buildBinaryAndConditionTree(data.conditions());
        promo.setCondition(rootCondition);

        // TODO si funciona para promos, lo aplico igual para acciones, de momento hardcodeo
        Action action = new TotalDiscountAction(new TotalDiscountActionDTO("", 10));
        promo.setAction(action);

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
