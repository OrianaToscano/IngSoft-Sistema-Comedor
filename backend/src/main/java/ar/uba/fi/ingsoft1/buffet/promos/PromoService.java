package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.Action;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.actions.ActionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.actions.types.AndAction;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.Condition;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionMapper;
import ar.uba.fi.ingsoft1.buffet.promos.conditions.types.AndCondition;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.OrderComparisonDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoApplyDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.dtos.PromoShowDTO;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewBuilder;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableService;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.user.UserService;
import ar.uba.fi.ingsoft1.buffet.user.dtos.UserDTO;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
    // TODO verificar si conviene que sea el repository en lugar del service por tema de dependencia
    // O quizas conviene modularizar esta lógica en components
    private final PurchasableService purchasableService;
    private final UserService userService;

    public PromoService(PromoRepository promoRepository, ConditionMapper conditionMapper, ActionMapper actionMapper, PurchasableService purchasableService, UserService userService) {
        this.promoRepository = promoRepository;
        this.conditionMapper = conditionMapper;
        this.actionMapper = actionMapper;
        this.purchasableService = purchasableService;
        this.userService = userService;
    }

    @Transactional
    public List<PromoShowDTO> getApplicablePromos(OrderCreateDTO data) {
        List<PromoShowDTO> applicablePromos = new ArrayList<PromoShowDTO>();

        OrderPreview order = buildPreviewFrom(data);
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
    public OrderComparisonDTO applyPromos(PromoApplyDTO dto) {
        OrderPreview order = buildPreviewFrom(dto.order());

        for (Long promoId : dto.promoIds()) {
            Promo promo = getPromoById(promoId);

            if (promo != null && promo.evaluate(order)) {
                promo.apply(order);
            }
        }

        return new OrderComparisonDTO(order);
    }

    private OrderPreview buildPreviewFrom(OrderCreateDTO dto) {

        OrderPreviewBuilder previewBuilder = new OrderPreviewBuilder();

        Map<Long, PurchasableDTO> allPurchasablesById = purchasableService.getPurchasables()
                .stream()
                .collect(Collectors.toMap(PurchasableDTO::id, Function.identity()));

        for (PurchasableItem purchasableItem : dto.purchasables()) {
            PurchasableDTO purchasableDTO = allPurchasablesById.get(purchasableItem.id());
            Float price = purchasableDTO.price();

            previewBuilder.addItem(new OrderPreviewItem(purchasableItem, price));
        }

        UserDTO userDTO = getUserByUsername(dto.username());

        return previewBuilder
                .setOrder(dto)
                .setMail(userDTO.email())
                .setRole(userDTO.role())
                .setPurchasables(allPurchasablesById)
                .build();
    }

    private UserDTO getUserByUsername(String username) {
        Optional<UserDTO> maybeUser = userService.getUserByUsername(username);

        if (maybeUser.isEmpty()) {
            throw new OpenApiResourceNotFoundException("Invalid Username for order");
        }

        return maybeUser.get();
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
