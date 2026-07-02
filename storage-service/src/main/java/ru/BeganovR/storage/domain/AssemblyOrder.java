package ru.BeganovR.storage.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.storage.domain.enums.AssemblyOrderStatus;
import ru.BeganovR.storage.domain.enums.SourceOrderType;
import ru.BeganovR.storage.domain.exceptions.DomainValidationException;

import java.util.UUID;

@Entity
@Table(name = "assembly_orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssemblyOrder extends BaseEntity {

    @Column(name = "source_order_id", nullable = false)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_order_type", nullable = false)
    private SourceOrderType sourceOrderType;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssemblyOrderStatus status;

    @Column(name = "employee_id")
    private UUID employeeId;

    @Column(name = "trace_id", nullable = false)
    private UUID traceId;

    @Column(name = "fail_reason")
    private String failReason;

    public AssemblyOrder(UUID sourceOrderId, SourceOrderType sourceOrderType, UUID carId, UUID traceId) {
        if (sourceOrderId == null) throw new DomainValidationException("Отсутствует sourceOrderId");
        if (sourceOrderType == null) throw new DomainValidationException("Отсутствует sourceOrderType");
        if (carId == null) throw new DomainValidationException("Отсутствует carId");
        if (traceId == null) throw new DomainValidationException("Отсутствует traceId");
        this.sourceOrderId = sourceOrderId;
        this.sourceOrderType = sourceOrderType;
        this.carId = carId;
        this.traceId = traceId;
        this.status = AssemblyOrderStatus.CREATED;
    }

    public void assignEmployee(UUID employeeId) {
        this.employeeId = employeeId;
    }

    public void markAssembled() {
        this.status = AssemblyOrderStatus.ASSEMBLED;
    }

    public void markFailed(String reason) {
        this.status = AssemblyOrderStatus.FAIL;
        this.failReason = reason;
    }
}
