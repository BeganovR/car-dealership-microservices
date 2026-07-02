package ru.BeganovR.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.BeganovR.storage.domain.Component;

import java.util.UUID;

public interface ComponentRepository extends JpaRepository<Component, UUID> {}
