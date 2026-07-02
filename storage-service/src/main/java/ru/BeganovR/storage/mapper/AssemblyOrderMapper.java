package ru.BeganovR.storage.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.storage.domain.AssemblyOrder;
import ru.BeganovR.storage.dto.AssemblyOrderDTO;

@Mapper(componentModel = "spring")
public interface AssemblyOrderMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "sourceOrderType", expression = "java(order.getSourceOrderType().name())")
    AssemblyOrderDTO toDTO(AssemblyOrder order);
}
