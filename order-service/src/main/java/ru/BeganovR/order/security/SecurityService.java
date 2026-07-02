package ru.BeganovR.order.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.order.repository.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SecurityService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        String keycloakId = getCurrentKeycloakId();
        return userRepository.findByKeycloakId(UUID.fromString(keycloakId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Пользователь с keycloakId=" + keycloakId + " не найден"));
    }

    public String getCurrentKeycloakId() {
        JwtAuthenticationToken auth = (JwtAuthenticationToken) SecurityContextHolder
                .getContext().getAuthentication();
        return auth.getToken().getSubject();
    }
}
