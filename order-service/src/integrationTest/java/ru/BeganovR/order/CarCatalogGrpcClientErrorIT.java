package ru.BeganovR.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CarCatalogGrpcClientErrorIT extends BaseIntegrationTest {
    @DynamicPropertySource
    static void overrideGrpcAddress(DynamicPropertyRegistry registry) {
        registry.add("grpc.client.storage-service.address", () ->  "static://localhost:1");
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void getAvailableCars_serviceUnavailable_returns503() throws Exception {
        mockMvc.perform(get("/api/v1/cars").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void getAvailableCarById_serviceUnavailable_returns503() throws Exception {
        mockMvc.perform(get("/api/v1/cars/00000000-0000-0000-0000-000000000001") .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isServiceUnavailable());
    }
}