package ru.BeganovR.storage.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.storage.dto.ComponentDTO;
import ru.BeganovR.storage.dto.CreateComponentDTO;
import ru.BeganovR.storage.service.ComponentService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/components")
@RequiredArgsConstructor
public class ComponentController {

    private final ComponentService componentService;

    @Operation(summary = "Список компонентов")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<ComponentDTO> findAll() {
        return componentService.findAll();
    }

    @Operation(summary = "Компонент по ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ComponentDTO findById(@PathVariable UUID id) {
        return componentService.findByIdDTO(id);
    }

    @Operation(summary = "Добавить компонент")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public ComponentDTO create(@RequestBody CreateComponentDTO dto) {
        return componentService.create(dto);
    }

    @Operation(summary = "Удалить компонент")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void delete(@PathVariable UUID id) {
        componentService.delete(id);
    }
}
