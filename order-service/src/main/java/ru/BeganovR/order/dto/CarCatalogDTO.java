package ru.BeganovR.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CarCatalogDTO(
        UUID id,
        String status,
        String brand,
        String model,
        String body,
        String drive,
        String color,
        String transmissionType,
        BigDecimal price,
        boolean availableForTestDrive,
        String engineName,
        String engineFuelType,
        int engineHorsePower,
        double engineVolume
) {}
