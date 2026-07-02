package ru.BeganovR.storage.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "dealership.topic";
    public static final String ORDER_SENT_FOR_APPROVAL_QUEUE = "order.sent-for-approval.queue";
    public static final String ORDER_APPROVED_QUEUE = "order.approved.queue";
    public static final String ORDER_REJECTED_QUEUE = "order.rejected.queue";
    public static final String ROUTING_KEY_SENT_FOR_APPROVAL = "order.sent-for-approval";
    public static final String ROUTING_KEY_APPROVED = "order.approved";
    public static final String ROUTING_KEY_REJECTED = "order.rejected";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue orderSentForApprovalQueue() {
        return QueueBuilder.durable(ORDER_SENT_FOR_APPROVAL_QUEUE).build();
    }

    @Bean
    public Queue orderApprovedQueue() {
        return QueueBuilder.durable(ORDER_APPROVED_QUEUE).build();
    }

    @Bean
    public Queue orderRejectedQueue() {
        return QueueBuilder.durable(ORDER_REJECTED_QUEUE).build();
    }

    @Bean
    public Binding orderSentForApprovalBinding(Queue orderSentForApprovalQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderSentForApprovalQueue).to(exchange).with(ROUTING_KEY_SENT_FOR_APPROVAL);
    }

    @Bean
    public Binding orderApprovedBinding(Queue orderApprovedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderApprovedQueue).to(exchange).with(ROUTING_KEY_APPROVED);
    }

    @Bean
    public Binding orderRejectedBinding(Queue orderRejectedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(orderRejectedQueue).to(exchange).with(ROUTING_KEY_REJECTED);
    }
}
