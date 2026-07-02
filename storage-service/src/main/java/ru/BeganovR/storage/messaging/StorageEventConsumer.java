package ru.BeganovR.storage.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.common.event.OrderSentForApprovalEvent;
import ru.BeganovR.storage.config.RabbitMQConfig;
import ru.BeganovR.storage.domain.ProcessedEvent;
import ru.BeganovR.storage.repository.ProcessedEventRepository;
import ru.BeganovR.storage.service.AssemblyOrderService;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageEventConsumer {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processedEventRepository;
    private final AssemblyOrderService assemblyOrderService;

    @RabbitListener(queues = RabbitMQConfig.ORDER_SENT_FOR_APPROVAL_QUEUE)
    @Transactional
    public void onOrderSentForApproval(byte[] payload) throws IOException {
        OrderSentForApprovalEvent event = objectMapper.readValue(payload, OrderSentForApprovalEvent.class);
        MDC.put("traceId", event.traceId().toString());
        try {
            if (processedEventRepository.existsById(event.eventId())) return;
            processedEventRepository.save(new ProcessedEvent(event.eventId()));
            log.info("Получен заказ на согласование: orderId={}, type={}", event.orderId(), event.orderType());
            assemblyOrderService.processOrderSentForApproval(event);
        } finally {
            MDC.remove("traceId");
        }
    }
}
