package ru.BeganovR.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.dto.UserDTO;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", expression = "java(user.getRole().name())")
    UserDTO toDTO(User user);
}
