package ru.BeganovR.order.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.common.event.OrderApprovedEvent;
import ru.BeganovR.common.event.OrderRejectedEvent;
import ru.BeganovR.order.config.RabbitMQConfig;
import ru.BeganovR.order.domain.ProcessedEvent;
import ru.BeganovR.order.repository.ProcessedEventRepository;
import ru.BeganovR.order.service.OrderService;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processedEventRepository;
    private final OrderService orderService;

    @RabbitListener(queues = RabbitMQConfig.ORDER_APPROVED_QUEUE)
    @Transactional
    public void onOrderApproved(byte[] payload) throws IOException {
        OrderApprovedEvent event = objectMapper.readValue(payload, OrderApprovedEvent.class);
        MDC.put("traceId", event.traceId().toString());
        try {
            if (processedEventRepository.existsById(event.eventId())) return;
            processedEventRepository.save(new ProcessedEvent(event.eventId()));
            log.info("Заказ {} одобрен складом", event.orderId());
            orderService.changeStatusToReadyForPickup(event.orderId());
        } finally {
            MDC.remove("traceId");
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_REJECTED_QUEUE)
    @Transactional
    public void onOrderRejected(byte[] payload) throws IOException {
        OrderRejectedEvent event = objectMapper.readValue(payload, OrderRejectedEvent.class);
        MDC.put("traceId", event.traceId().toString());
        try {
            if (processedEventRepository.existsById(event.eventId())) return;
            processedEventRepository.save(new ProcessedEvent(event.eventId()));
            log.info("Заказ {} отклонён складом: {}", event.orderId(), event.reason());
            orderService.changeStatusToCancelled(event.orderId());
        } finally {
            MDC.remove("traceId");
        }
    }
}
