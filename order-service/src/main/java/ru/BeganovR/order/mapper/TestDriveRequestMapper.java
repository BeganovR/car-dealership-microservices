package ru.BeganovR.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.order.domain.TestDriveRequest;
import ru.BeganovR.order.dto.TestDriveRequestDTO;

@Mapper(componentModel = "spring")
public interface TestDriveRequestMapper {

    @Mapping(source = "client.id", target = "clientId")
    TestDriveRequestDTO toDTO(TestDriveRequest request);
}
