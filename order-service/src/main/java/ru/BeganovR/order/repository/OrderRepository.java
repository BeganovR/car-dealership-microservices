package ru.BeganovR.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.order.domain.AbstractOrder;
import ru.BeganovR.order.domain.User;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<AbstractOrder, UUID> {
    List<AbstractOrder> findByClient(User client);
}
