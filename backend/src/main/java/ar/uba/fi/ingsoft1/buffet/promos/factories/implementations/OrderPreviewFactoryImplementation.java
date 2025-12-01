package ar.uba.fi.ingsoft1.buffet.promos.factories.implementations;

import ar.uba.fi.ingsoft1.buffet.orders.dtos.OrderCreateDTO;
import ar.uba.fi.ingsoft1.buffet.promos.factories.interfaces.OrderPreviewFactory;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreview;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewBuilder;
import ar.uba.fi.ingsoft1.buffet.promos.preview.OrderPreviewItem;
import ar.uba.fi.ingsoft1.buffet.purchasables.PurchasableService;
import ar.uba.fi.ingsoft1.buffet.purchasables.dtos.PurchasableDTO;
import ar.uba.fi.ingsoft1.buffet.stock.PurchasableItem;
import ar.uba.fi.ingsoft1.buffet.user.UserService;
import ar.uba.fi.ingsoft1.buffet.user.dtos.UserDTO;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OrderPreviewFactoryImplementation implements OrderPreviewFactory {

    private final PurchasableService purchasableService;
    private final UserService userService;

    public OrderPreviewFactoryImplementation(PurchasableService purchasableService, UserService userService) {
        this.purchasableService = purchasableService;
        this.userService = userService;
    }

    @Override
    public OrderPreview createFrom(OrderCreateDTO dto, String username) {
        OrderPreviewBuilder previewBuilder = new OrderPreviewBuilder();

        Map<Long, PurchasableDTO> allPurchasablesById = purchasableService.getPurchasables()
                .stream()
                .collect(Collectors.toMap(PurchasableDTO::id, Function.identity()));

        for (PurchasableItem purchasableItem : dto.purchasables()) {
            if (!allPurchasablesById.containsKey(purchasableItem.id())) continue;
            PurchasableDTO purchasableDTO = allPurchasablesById.get(purchasableItem.id());
            Float price = purchasableDTO.price();

            previewBuilder.addItem(new OrderPreviewItem(purchasableItem, price));
        }

        UserDTO userDTO = getUserByUsername(username);

        return previewBuilder
                .setOrder(dto)
                .setPaymentMethod(dto.paymentMethod())
                .setUsername(username)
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
}
