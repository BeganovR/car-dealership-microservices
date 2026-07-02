package ru.BeganovR.order.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import ru.BeganovR.order.repository.OrderRepository;

import java.util.UUID;

@Component("orderSecurityService")
@RequiredArgsConstructor
public class OrderSecurityService {

    private final OrderRepository orderRepository;

    public boolean isOwner(UUID orderId, Authentication authentication) {
        String keycloakId = ((JwtAuthenticationToken) authentication).getToken().getSubject();
        return orderRepository.findById(orderId)
                .map(order -> {
                    UUID ownerKeycloakId = order.getClient().getKeycloakId();
                    return ownerKeycloakId != null && ownerKeycloakId.toString().equals(keycloakId);
                })
                .orElse(false);
    }
}
