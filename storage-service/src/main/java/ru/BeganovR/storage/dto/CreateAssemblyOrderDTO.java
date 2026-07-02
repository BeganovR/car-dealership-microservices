package ru.BeganovR.storage.dto;

import java.util.UUID;

public record CreateAssemblyOrderDTO(
        UUID sourceOrderId,
        String sourceOrderType,
        UUID carId,
        UUID traceId
) {}
