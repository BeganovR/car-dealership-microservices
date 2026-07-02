package ru.BeganovR.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.common.event.OrderSentForApprovalEvent;
import ru.BeganovR.order.config.RabbitMQConfig;
import ru.BeganovR.order.domain.AbstractOrder;
import ru.BeganovR.order.domain.CustomOrder;
import ru.BeganovR.order.domain.OutboxEvent;
import ru.BeganovR.order.domain.StockOrder;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.OrderStatus;
import ru.BeganovR.order.domain.exceptions.AccessDeniedException;
import ru.BeganovR.order.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.order.dto.OrderDTO;
import ru.BeganovR.order.mapper.OrderMapper;
import ru.BeganovR.order.repository.OrderRepository;
import ru.BeganovR.order.repository.OutboxEventRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OrderDTO createStockOrder(UUID carId, User client) {
        User manager = userService.findManager()
                .orElseThrow(() -> new IllegalStateException("Нет доступных менеджеров"));
        AbstractOrder order = orders.save(new StockOrder(carId, client, manager));
        return orderMapper.toDTO(order);
    }

    public OrderDTO createCustomOrder(UUID carId, User client) {
        User manager = userService.findManager()
                .orElseThrow(() -> new IllegalStateException("Нет доступных менеджеров"));
        AbstractOrder order = orders.save(new CustomOrder(carId, client, manager));
        return orderMapper.toDTO(order);
    }

    public void changeStatusOrder(UUID orderId, OrderStatus newStatus) {
        AbstractOrder order = orders.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с id=" + orderId + " не найден"));
        order.changeStatus(newStatus);
        orders.save(order);

        if (newStatus == OrderStatus.PAID) {
            publishSentForApproval(order);
        }
    }

    public void changeStatusToReadyForPickup(UUID orderId) {
        AbstractOrder order = orders.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с id=" + orderId + " не найден"));
        order.changeStatus(OrderStatus.READY_FOR_PICKUP);
        orders.save(order);
    }

    public void changeStatusToCancelled(UUID orderId) {
        AbstractOrder order = orders.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с id=" + orderId + " не найден"));
        order.changeStatus(OrderStatus.CANCELLED);
        orders.save(order);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(UUID orderId) {
        return orders.findById(orderId)
                .map(orderMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с id=" + orderId + " не найден"));
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersDTO(User user) {
        return switch (user.getRole()) {
            case CLIENT -> orders.findByClient(user).stream().map(orderMapper::toDTO).toList();
            case MANAGER, SYSTEM_ADMIN -> orders.findAll().stream().map(orderMapper::toDTO).toList();
            default -> throw new AccessDeniedException("Недостаточно прав");
        };
    }

    private void publishSentForApproval(AbstractOrder order) {
        String orderType = order.getOrderType();
        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                UUID.randomUUID(), order.getId(), orderType, order.getCarId(), order.getTraceId()
        );
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(OutboxEvent.of(
                    event.eventId(), order.getId(),
                    RabbitMQConfig.ROUTING_KEY_SENT_FOR_APPROVAL,
                    payload, order.getTraceId()
            ));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации события", e);
        }
    }
}
