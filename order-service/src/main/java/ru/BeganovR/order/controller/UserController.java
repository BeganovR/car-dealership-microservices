package ru.BeganovR.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.Role;
import ru.BeganovR.order.dto.CreateUserDTO;
import ru.BeganovR.order.dto.UserDTO;
import ru.BeganovR.order.mapper.UserMapper;
import ru.BeganovR.order.security.SecurityService;
import ru.BeganovR.order.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final SecurityService securityService;

    @Operation(summary = "Список пользователей")
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public List<UserDTO> getAll() {
        return userService.findAll().stream().map(userMapper::toDTO).toList();
    }

    @Operation(summary = "Текущий пользователь")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserDTO getMe() {
        return userMapper.toDTO(securityService.getCurrentUser());
    }

    @Operation(summary = "Создать пользователя")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserDTO create(@RequestBody CreateUserDTO dto) {
        User user = new User.UserBuilder()
                .username(dto.username())
                .role(Role.valueOf(dto.role().toUpperCase()))
                .keycloakId(dto.keycloakId())
                .build();
        return userMapper.toDTO(userService.save(user));
    }
}
