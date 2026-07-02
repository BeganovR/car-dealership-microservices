package ru.BeganovR.storage.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.dto.CarDTO;

@Mapper(componentModel = "spring")
public interface CarMapper {

    @Mapping(target = "status", expression = "java(car.getStatus().name())")
    @Mapping(target = "body", expression = "java(car.getBody().name())")
    @Mapping(target = "drive", expression = "java(car.getDrive().name())")
    @Mapping(target = "color", expression = "java(car.getColor().name())")
    @Mapping(target = "transmissionType", expression = "java(car.getTransmissionType().name())")
    @Mapping(target = "engineName", expression = "java(car.getEngine().getName())")
    @Mapping(target = "engineFuelType", expression = "java(car.getEngine().getFuelType().name())")
    @Mapping(target = "engineHorsePower", expression = "java(car.getEngine().getHorsePower().value())")
    @Mapping(target = "engineVolume", expression = "java(car.getEngine().getVolume().value())")
    CarDTO toDTO(Car car);
}
