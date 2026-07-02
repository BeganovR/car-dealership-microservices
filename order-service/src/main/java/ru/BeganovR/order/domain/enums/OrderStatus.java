package ru.BeganovR.order.domain.enums;

public enum OrderStatus {
    NEW,
    MANAGER_CONFIRMED,
    WAREHOUSE_CONFIRMED,
    AWAITING_PAYMENT,
    PAID,
    READY_FOR_PICKUP,
    COMPLETED,
    CANCELLED
}
