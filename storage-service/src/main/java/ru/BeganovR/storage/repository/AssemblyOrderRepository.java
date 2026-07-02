package ru.BeganovR.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.storage.domain.AssemblyOrder;

import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderRepository extends JpaRepository<AssemblyOrder, UUID> {
    Optional<AssemblyOrder> findBySourceOrderId(UUID sourceOrderId);
}
