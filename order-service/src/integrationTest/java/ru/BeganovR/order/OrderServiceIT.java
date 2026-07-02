package ru.BeganovR.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.OrderStatus;
import ru.BeganovR.order.domain.enums.Role;
import ru.BeganovR.order.repository.OrderRepository;
import ru.BeganovR.order.repository.OutboxEventRepository;
import ru.BeganovR.order.repository.UserRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderServiceIT extends BaseIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired OutboxEventRepository outboxEventRepository;

    private UUID clientKeycloakId;
    private UUID managerId;

    @BeforeEach
    void setUp() {
        outboxEventRepository.deleteAll();
        orderRepository.deleteAll();

        clientKeycloakId = UUID.randomUUID();
        User client = new User.UserBuilder()
                .username("client_" + clientKeycloakId)
                .role(Role.CLIENT)
                .keycloakId(clientKeycloakId)
                .build();
        userRepository.save(client);

        User manager = userRepository.findFirstByRole(Role.MANAGER)
                .orElseGet(() -> userRepository.save(
                        new User.UserBuilder().username("manager_test").role(Role.MANAGER).build()
                ));
        managerId = manager.getId();
    }

    @Test
    void createStockOrder_returnsCreatedWithNewStatus() throws Exception {
        UUID carId = UUID.randomUUID();

        mockMvc.perform(post("/api/orders/stock")
                        .contentType("application/json")
                        .content("{\"carId\":\"" + carId + "\"}")
                        .with(jwt()
                                .jwt(j -> j.subject(clientKeycloakId.toString())
                                        .claim("realm_access", java.util.Map.of("roles", java.util.List.of("CLIENT"))))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderStatus").value("NEW"));
    }

    @Test
    void changeStatusToPaid_createsOutboxEvent() throws Exception {
        UUID carId = UUID.randomUUID();

        MvcResult createResult = mockMvc.perform(post("/api/orders/stock")
                        .contentType("application/json")
                        .content("{\"carId\":\"" + carId + "\"}")
                        .with(jwt()
                                .jwt(j -> j.subject(clientKeycloakId.toString())
                                        .claim("realm_access", java.util.Map.of("roles", java.util.List.of("CLIENT"))))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isCreated())
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        String orderId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(body).get("id").asText();

        SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor managerJwt = jwt()
                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_MANAGER"));

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .contentType("application/json")
                        .content("{\"status\":\"MANAGER_CONFIRMED\"}")
                        .with(managerJwt))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .contentType("application/json")
                        .content("{\"status\":\"AWAITING_PAYMENT\"}")
                        .with(managerJwt))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .contentType("application/json")
                        .content("{\"status\":\"PAID\"}")
                        .with(managerJwt))
                .andExpect(status().isOk());

        assertThat(outboxEventRepository.findAll())
                .hasSize(1)
                .first()
                .satisfies(e -> {
                    assertThat(e.getRoutingKey()).isEqualTo("order.sent-for-approval");
                    assertThat(e.getAggregateId()).isEqualTo(UUID.fromString(orderId));
                });
    }

    @Test
    void unauthenticatedRequest_returns401() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }
}
