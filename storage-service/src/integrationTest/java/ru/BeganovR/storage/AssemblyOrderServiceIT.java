package ru.BeganovR.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.BeganovR.common.event.OrderSentForApprovalEvent;
import ru.BeganovR.storage.domain.enums.AssemblyOrderStatus;
import ru.BeganovR.storage.domain.enums.OutboxStatus;
import ru.BeganovR.storage.repository.AssemblyOrderRepository;
import ru.BeganovR.storage.repository.OutboxEventRepository;
import ru.BeganovR.storage.service.AssemblyOrderService;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AssemblyOrderServiceIT extends BaseIntegrationTest {

    @Autowired AssemblyOrderService assemblyOrderService;
    @Autowired AssemblyOrderRepository assemblyOrderRepository;
    @Autowired OutboxEventRepository outboxEventRepository;

    @BeforeEach
    void setUp() {
        outboxEventRepository.deleteAll();
        assemblyOrderRepository.deleteAll();
    }

    @Test
    void processOrderForNonExistentCar_createsFailedAssemblyAndRejectsEvent() {
        UUID nonExistentCarId = UUID.randomUUID();
        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                UUID.randomUUID(), UUID.randomUUID(), "STOCK", nonExistentCarId, UUID.randomUUID()
        );

        assemblyOrderService.processOrderSentForApproval(event);

        assertThat(assemblyOrderRepository.findAll())
                .hasSize(1)
                .first()
                .satisfies(ao -> {
                    assertThat(ao.getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);
                    assertThat(ao.getFailReason()).contains(nonExistentCarId.toString());
                });

        assertThat(outboxEventRepository.findAll())
                .hasSize(1)
                .first()
                .satisfies(e -> {
                    assertThat(e.getRoutingKey()).isEqualTo("order.rejected");
                    assertThat(e.getStatus()).isEqualTo(OutboxStatus.PENDING);
                });
    }

    @Test
    void migrationTables_allPresent() {
        assertThat(assemblyOrderRepository.count()).isGreaterThanOrEqualTo(0);
        assertThat(outboxEventRepository.count()).isGreaterThanOrEqualTo(0);
    }
}
