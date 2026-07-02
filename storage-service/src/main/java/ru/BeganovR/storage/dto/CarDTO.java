package ru.BeganovR.storage.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CarDTO(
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
        Integer engineHorsePower,
        Double engineVolume
) {}
