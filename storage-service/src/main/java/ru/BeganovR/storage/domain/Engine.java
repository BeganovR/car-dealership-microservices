package ru.BeganovR.storage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.storage.domain.converter.EngineVolumeConverter;
import ru.BeganovR.storage.domain.converter.HorsePowerConverter;
import ru.BeganovR.storage.domain.enums.FuelType;

@Embeddable
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Engine {

    @Column(name = "engine_name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "engine_fuel_type")
    private FuelType fuelType;

    @Convert(converter = HorsePowerConverter.class)
    @Column(name = "engine_horse_power")
    private HorsePower horsePower;

    @Convert(converter = EngineVolumeConverter.class)
    @Column(name = "engine_volume")
    private EngineVolume volume;
}
