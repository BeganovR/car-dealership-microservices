package ru.BeganovR.storage.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.common.event.OrderApprovedEvent;
import ru.BeganovR.common.event.OrderRejectedEvent;
import ru.BeganovR.common.event.OrderSentForApprovalEvent;
import ru.BeganovR.storage.config.RabbitMQConfig;
import ru.BeganovR.storage.domain.AssemblyOrder;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.domain.OutboxEvent;
import ru.BeganovR.storage.domain.enums.AssemblyOrderStatus;
import ru.BeganovR.storage.domain.enums.SourceOrderType;
import ru.BeganovR.storage.domain.enums.Status;
import ru.BeganovR.storage.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.storage.dto.AssemblyOrderDTO;
import ru.BeganovR.storage.dto.UpdateAssemblyOrderDTO;
import ru.BeganovR.storage.mapper.AssemblyOrderMapper;
import ru.BeganovR.storage.repository.AssemblyOrderRepository;
import ru.BeganovR.storage.repository.CarRepository;
import ru.BeganovR.storage.repository.OutboxEventRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AssemblyOrderService {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final OutboxEventRepository outboxRepository;
    private final CarService carService;
    private final CarRepository carRepository;
    private final ObjectMapper objectMapper;
    private final AssemblyOrderMapper assemblyOrderMapper;

    public void processOrderSentForApproval(OrderSentForApprovalEvent event) {
        SourceOrderType type = SourceOrderType.valueOf(event.orderType());
        AssemblyOrder assemblyOrder = new AssemblyOrder(
                event.orderId(), type, event.carId(), event.traceId()
        );

        Optional<Car> carOpt = carRepository.findById(event.carId());
        if (carOpt.isEmpty()) {
            String reason = "Машина с id=" + event.carId() + " не найдена";
            log.warn("Заказ {} отклонён: {}", event.orderId(), reason);
            assemblyOrder.markFailed(reason);
            assemblyOrderRepository.save(assemblyOrder);
            publishRejected(event, reason);
            return;
        }

        if (type == SourceOrderType.STOCK && carOpt.get().getStatus() != Status.AVAILABLE) {
            String reason = "Машина недоступна для заказа";
            log.warn("Заказ {} отклонён: {}", event.orderId(), reason);
            assemblyOrder.markFailed(reason);
            assemblyOrderRepository.save(assemblyOrder);
            publishRejected(event, reason);
            return;
        }

        if (type == SourceOrderType.STOCK) {
            carService.reserveCar(event.carId());
        }
        assemblyOrder.markAssembled();
        assemblyOrderRepository.save(assemblyOrder);
        publishApproved(event);
    }

    private void publishApproved(OrderSentForApprovalEvent event) {
        OrderApprovedEvent approved = new OrderApprovedEvent(UUID.randomUUID(), event.orderId(), event.traceId());
        saveOutboxEvent(approved.eventId(), event.orderId(), RabbitMQConfig.ROUTING_KEY_APPROVED, approved, event.traceId());
    }

    private void publishRejected(OrderSentForApprovalEvent event, String reason) {
        OrderRejectedEvent rejected = new OrderRejectedEvent(UUID.randomUUID(), event.orderId(), reason, event.traceId());
        saveOutboxEvent(rejected.eventId(), event.orderId(), RabbitMQConfig.ROUTING_KEY_REJECTED, rejected, event.traceId());
    }

    private void saveOutboxEvent(UUID eventId, UUID aggregateId, String routingKey, Object payload, UUID traceId) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            outboxRepository.save(OutboxEvent.of(eventId, aggregateId, routingKey, json, traceId));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации события", e);
        }
    }

    @Transactional(readOnly = true)
    public List<AssemblyOrderDTO> findAll() {
        return assemblyOrderRepository.findAll().stream().map(assemblyOrderMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public AssemblyOrderDTO findById(UUID id) {
        return assemblyOrderMapper.toDTO(getById(id));
    }

    public AssemblyOrderDTO create(UUID sourceOrderId, String orderType, UUID carId, UUID traceId) {
        AssemblyOrder order = new AssemblyOrder(
                sourceOrderId, SourceOrderType.valueOf(orderType.toUpperCase()), carId, traceId
        );
        return assemblyOrderMapper.toDTO(assemblyOrderRepository.save(order));
    }

    public AssemblyOrderDTO update(UUID id, UpdateAssemblyOrderDTO dto) {
        AssemblyOrder order = getById(id);
        if (dto.status() != null) {
            AssemblyOrderStatus newStatus = AssemblyOrderStatus.valueOf(dto.status().toUpperCase());
            if (newStatus == AssemblyOrderStatus.ASSEMBLED) order.markAssembled();
            else if (newStatus == AssemblyOrderStatus.FAIL) order.markFailed(dto.failReason());
        }
        if (dto.employeeId() != null) order.assignEmployee(dto.employeeId());
        return assemblyOrderMapper.toDTO(assemblyOrderRepository.save(order));
    }

    public void delete(UUID id) {
        AssemblyOrder order = getById(id);
        assemblyOrderRepository.delete(order);
    }

    private AssemblyOrder getById(UUID id) {
        return assemblyOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ на сборку с id=" + id + " не найден"));
    }
}
