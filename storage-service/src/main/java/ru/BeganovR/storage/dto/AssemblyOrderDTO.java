package ru.BeganovR.storage.dto;

import java.time.Instant;
import java.util.UUID;

public record AssemblyOrderDTO(
        UUID id,
        UUID sourceOrderId,
        String sourceOrderType,
        UUID carId,
        String status,
        UUID employeeId,
        UUID traceId,
        String failReason,
        Instant createdAt,
        Instant updatedAt
) {}
