package ru.BeganovR.order.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.BeganovR.order.domain.enums.OrderStatus;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity
@DiscriminatorValue("CUSTOM")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomOrder extends AbstractOrder {

    public CustomOrder(UUID carId, User client, User manager) {
        super(carId, client, manager);
    }

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            OrderStatus.NEW, Set.of(OrderStatus.CANCELLED, OrderStatus.WAREHOUSE_CONFIRMED),
            OrderStatus.WAREHOUSE_CONFIRMED, Set.of(OrderStatus.CANCELLED, OrderStatus.AWAITING_PAYMENT),
            OrderStatus.AWAITING_PAYMENT, Set.of(OrderStatus.CANCELLED, OrderStatus.PAID),
            OrderStatus.PAID, Set.of(OrderStatus.READY_FOR_PICKUP, OrderStatus.CANCELLED),
            OrderStatus.READY_FOR_PICKUP, Set.of(OrderStatus.COMPLETED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    @Override
    public String getOrderType() {
        return "CUSTOM";
    }

    @Override
    protected Map<OrderStatus, Set<OrderStatus>> getAllowedTransitions() {
        return TRANSITIONS;
    }
}
