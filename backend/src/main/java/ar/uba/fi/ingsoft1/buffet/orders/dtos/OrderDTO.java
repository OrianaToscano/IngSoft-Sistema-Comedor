package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import java.time.LocalDateTime;
import java.util.List;

import ar.uba.fi.ingsoft1.buffet.orders.OrderState;
import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    private List<PurchasableOrderDTO> purchasable;
    private OrderState state;
    private LocalDateTime date;
    private String username;
    private Long id;
}
