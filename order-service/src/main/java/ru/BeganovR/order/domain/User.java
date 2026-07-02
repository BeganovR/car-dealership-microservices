package ru.BeganovR.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.order.domain.enums.Role;
import ru.BeganovR.order.domain.exceptions.AccessDeniedException;
import ru.BeganovR.order.domain.exceptions.DomainValidationException;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Column(name = "keycloak_id", unique = true)
    private UUID keycloakId;

    private User(UserBuilder builder) {
        this.username = builder.username;
        this.role = builder.role;
        this.keycloakId = builder.keycloakId;
    }

    public void requireRole(Role required) {
        if (this.role != required)
            throw new AccessDeniedException("Доступ запрещён для роли: " + this.role);
    }

    public void requireAnyRole(Role... allowed) {
        for (Role r : allowed) {
            if (this.role == r) return;
        }
        throw new AccessDeniedException("Доступ запрещён для роли: " + this.role);
    }

    public static class UserBuilder {
        private String username;
        private Role role;
        private UUID keycloakId;

        public UserBuilder username(String username) { this.username = username; return this; }
        public UserBuilder role(Role role) { this.role = role; return this; }
        public UserBuilder keycloakId(UUID keycloakId) { this.keycloakId = keycloakId; return this; }

        public User build() {
            if (username == null) throw new DomainValidationException("Отсутствует обязательный узел: username");
            if (role == null) throw new DomainValidationException("Отсутствует обязательный узел: role");
            return new User(this);
        }
    }
}
