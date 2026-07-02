package ru.BeganovR.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.Role;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByKeycloakId(UUID keycloakId);
    Optional<User> findFirstByRole(Role role);
}
