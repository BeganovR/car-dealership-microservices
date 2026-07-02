package ru.BeganovR.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.storage.domain.ProcessedEvent;

import java.util.UUID;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {}
