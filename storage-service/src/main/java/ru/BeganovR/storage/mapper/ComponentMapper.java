package ru.BeganovR.storage.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.storage.domain.Component;
import ru.BeganovR.storage.dto.ComponentDTO;

@Mapper(componentModel = "spring")
public interface ComponentMapper {

    @Mapping(target = "type", expression = "java(component.getType().name())")
    ComponentDTO toDTO(Component component);
}
