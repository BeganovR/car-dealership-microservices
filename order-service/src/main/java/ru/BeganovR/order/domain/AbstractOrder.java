package ru.BeganovR.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.order.domain.enums.OrderStatus;
import ru.BeganovR.order.domain.exceptions.DomainValidationException;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "order_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus;

    @Column(name = "trace_id", nullable = false)
    private UUID traceId;

    protected AbstractOrder(UUID carId, User client, User manager) {
        if (carId == null) throw new DomainValidationException("Отсутствует обязательный узел: carId");
        if (client == null) throw new DomainValidationException("Отсутствует обязательный узел: client");
        if (manager == null) throw new DomainValidationException("Отсутствует обязательный узел: manager");
        this.carId = carId;
        this.client = client;
        this.manager = manager;
        this.orderStatus = OrderStatus.NEW;
        this.traceId = UUID.randomUUID();
    }

    public abstract String getOrderType();

    protected abstract Map<OrderStatus, Set<OrderStatus>> getAllowedTransitions();

    public void changeStatus(OrderStatus newStatus) {
        if (newStatus == null) throw new DomainValidationException("Отсутствует обязательный узел: newStatus");
        if (!getAllowedTransitions().getOrDefault(this.orderStatus, Set.of()).contains(newStatus))
            throw new DomainValidationException("Недопустимый переход: " + this.orderStatus + " → " + newStatus);
        this.orderStatus = newStatus;
    }
}
