package ru.BeganovR.order.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TestDriveRequestDTO(
        UUID id,
        UUID clientId,
        UUID carId,
        LocalDateTime startTime
) {}
