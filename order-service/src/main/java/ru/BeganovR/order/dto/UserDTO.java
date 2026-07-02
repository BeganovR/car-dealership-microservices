package ru.BeganovR.order.dto;

import java.util.UUID;

public record UserDTO(UUID id, String username, String role, UUID keycloakId) {}
