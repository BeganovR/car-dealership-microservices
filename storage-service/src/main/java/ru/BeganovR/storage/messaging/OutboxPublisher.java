package ru.BeganovR.storage.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.storage.config.RabbitMQConfig;
import ru.BeganovR.storage.domain.OutboxEvent;
import ru.BeganovR.storage.domain.enums.OutboxStatus;
import ru.BeganovR.storage.repository.OutboxEventRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findByStatusForUpdate(OutboxStatus.PENDING);
        for (OutboxEvent event : pending) {
            try {
                MDC.put("traceId", event.getTraceId().toString());
                MessageProperties props = new MessageProperties();
                props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                Message message = new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), props);
                rabbitTemplate.send(RabbitMQConfig.EXCHANGE, event.getRoutingKey(), message);
                event.markSent();
                outboxRepository.save(event);
            } catch (Exception e) {
                log.warn("Не удалось отправить событие {}: {}", event.getRoutingKey(), e.getMessage());
            } finally {
                MDC.remove("traceId");
            }
        }
    }
}
