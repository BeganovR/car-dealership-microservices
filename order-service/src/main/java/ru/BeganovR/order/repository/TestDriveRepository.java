package ru.BeganovR.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.order.domain.TestDriveRequest;
import ru.BeganovR.order.domain.User;

import java.util.List;
import java.util.UUID;

public interface TestDriveRepository extends JpaRepository<TestDriveRequest, UUID> {
    List<TestDriveRequest> findByClient(User client);
}
