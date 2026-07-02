package ru.BeganovR.storage.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateComponentDTO(
        String type,
        String name,
        BigDecimal price,
        String compatibleBrand,
        List<String> compatibleModels
) {}
