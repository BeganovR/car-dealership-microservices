package ru.BeganovR.storage.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ComponentDTO(UUID id, String type, String name, BigDecimal price) {}
