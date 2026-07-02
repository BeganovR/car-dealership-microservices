package ru.BeganovR.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.BeganovR.order.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMigrationTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void migrationAppliedAndSeedDataPresent() {
        assertThat(userRepository.findAll()).isNotEmpty();
    }
}
