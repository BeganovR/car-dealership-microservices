package ru.BeganovR.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.ImageFromDockerfile;
import ru.BeganovR.order.BaseIntegrationTest;

import java.nio.file.Paths;
import java.time.Duration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CarCatalogGrpcClientT extends BaseIntegrationTest {
    static final Network storageNetwork = Network.newNetwork();

    static final PostgreSQLContainer<?> storagePostgres = new PostgreSQLContainer<>("postgres:17")
            .withNetwork(storageNetwork)
            .withNetworkAliases("storage-postgres")
            .withDatabaseName("storage_db")
            .withUsername("admin")
            .withPassword("admin");
    static final RabbitMQContainer storageRabbitmq = new RabbitMQContainer("rabbitmq:3.13-management")
            .withNetwork(storageNetwork)
            .withNetworkAliases("storage-rabbitmq")
            .withUser("admin", "admin");

    static final GenericContainer<?> storageService;

    static {
        storagePostgres.start();
        storageRabbitmq.start();

        storageService = new GenericContainer<>(
                new ImageFromDockerfile().withFileFromString("Dockerfile", """
                        FROM eclipse-temurin:21-jre-alpine
                        WORKDIR /app
                        COPY app.jar /app/app.jar
                        ENTRYPOINT ["java", "-jar", "/app/app.jar"]
                        """).withFileFromPath("app.jar", Paths.get("..", "storage-service",  "build", "libs", "storage-service.jar"))
        ).withNetwork(storageNetwork).withExposedPorts(9091).withEnv("SPRING_DATASOURCE_URL", "jdbc:postgresql://storage-postgres:5432/storage_db")
                .withEnv("SPRING_DATASOURCE_USERNAME", "admin").withEnv("SPRING_DATASOURCE_PASSWORD", "admin").withEnv("SPRING_RABBITMQ_HOST", "storage-rabbitmq")
                .withEnv("SPRING_RABBITMQ_PORT", "5672").withEnv("SPRING_RABBITMQ_USERNAME", "admin").withEnv("SPRING_RABBITMQ_PASSWORD", "admin")
                .withEnv("GRPC_SERVER_PORT", "9091").withEnv("SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI","http://localhost:9999/realms/test/protocol/openid-connect/certs")
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(2)));
        storageService.start();
    }

    @DynamicPropertySource
    static void overrideGrpcAddress(DynamicPropertyRegistry registry) {
        registry.add("grpc.client.storage-service.address", () -> "static://localhost:" + storageService.getMappedPort(9091));
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void getAvailableCars_authenticatedUser_returnsOkWithList()  throws Exception {
        mockMvc.perform(get("/api/v1/cars").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))).andExpect(status().isOk()) .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getAvailableCars_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/cars")).andExpect(status().isUnauthorized());
    }

    @Test
    void getAvailableCarById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/cars/00000000-0000-0000-0000-000000000099")
                .with(jwt().authorities(new  SimpleGrantedAuthority("ROLE_USER")))).andExpect(status().isNotFound());

    }
}