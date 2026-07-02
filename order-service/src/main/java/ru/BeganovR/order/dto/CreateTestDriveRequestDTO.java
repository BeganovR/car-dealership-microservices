package ru.BeganovR.order.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTestDriveRequestDTO(UUID carId, LocalDateTime startTime) {}
