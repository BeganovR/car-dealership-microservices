package ru.BeganovR.common.event;

import java.util.UUID;

public record OrderApprovedEvent(
        UUID eventId,
        UUID orderId,
        UUID traceId
) {}
