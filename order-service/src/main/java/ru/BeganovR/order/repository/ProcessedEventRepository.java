package ru.BeganovR.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.order.domain.ProcessedEvent;

import java.util.UUID;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {}
