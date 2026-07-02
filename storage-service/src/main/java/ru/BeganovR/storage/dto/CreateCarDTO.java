package ru.BeganovR.storage.dto;

import ru.BeganovR.storage.domain.enums.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCarDTO(
        String brand,
        String model,
        BodyType body,
        Drive drive,
        Colors color,
        TransmissionType transmissionType,
        BigDecimal price,
        String engineName,
        FuelType fuelType,
        Integer horsePower,
        Double engineVolume,
        UUID wheelsId,
        UUID transmissionId,
        UUID steeringId,
        UUID interiorId
) {}
