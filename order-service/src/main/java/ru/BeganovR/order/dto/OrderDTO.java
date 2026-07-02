package ru.BeganovR.order.dto;

import java.util.UUID;

public record OrderDTO(
        UUID id,
        String orderType,
        String orderStatus,
        UUID clientId,
        UUID managerId,
        UUID carId,
        UUID traceId
) {}
