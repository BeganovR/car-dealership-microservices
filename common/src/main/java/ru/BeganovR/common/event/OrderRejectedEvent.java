package ru.BeganovR.common.event;

import java.util.UUID;

public record OrderRejectedEvent(
        UUID eventId,
        UUID orderId,
        String reason,
        UUID traceId
) {}
