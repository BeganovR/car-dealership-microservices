package ru.BeganovR.common.event;

import java.util.UUID;

public record OrderSentForApprovalEvent(
        UUID eventId,
        UUID orderId,
        String orderType,
        UUID carId,
        UUID traceId
) {}
