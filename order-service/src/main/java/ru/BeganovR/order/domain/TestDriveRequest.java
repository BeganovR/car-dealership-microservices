package ru.BeganovR.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.order.domain.exceptions.DomainValidationException;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "test_drive_requests")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TestDriveRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    public TestDriveRequest(UUID carId, User client, LocalDateTime startTime) {
        if (carId == null) throw new DomainValidationException("Обязательный узел carId отсутствует");
        if (client == null) throw new DomainValidationException("Обязательный узел client отсутствует");
        if (startTime == null || startTime.isBefore(LocalDateTime.now()))
            throw new DomainValidationException("Некорректное время тест-драйва");
        this.carId = carId;
        this.client = client;
        this.startTime = startTime;
    }
}
