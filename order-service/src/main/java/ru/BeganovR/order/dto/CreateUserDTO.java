package ru.BeganovR.order.dto;

import java.util.UUID;

public record CreateUserDTO(String username, String role, UUID keycloakId) {}
