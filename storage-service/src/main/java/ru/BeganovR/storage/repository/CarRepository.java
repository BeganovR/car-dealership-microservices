package ru.BeganovR.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.domain.enums.Status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository extends JpaRepository<Car, UUID>, JpaSpecificationExecutor<Car> {
    List<Car> findAllByStatus(Status status);
    Optional<Car> findByIdAndStatus(UUID id, Status status);
}
