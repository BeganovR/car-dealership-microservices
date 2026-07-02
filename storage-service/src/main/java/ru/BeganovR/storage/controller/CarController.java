package ru.BeganovR.storage.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.storage.dto.CarDTO;
import ru.BeganovR.storage.dto.CreateCarDTO;
import ru.BeganovR.storage.service.CarService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @Operation(summary = "Каталог автомобилей")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<CarDTO> getCatalog(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model) {
        return carService.getCatalog(brand, model);
    }

    @Operation(summary = "Автомобиль по ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public CarDTO getById(@PathVariable UUID id) {
        return carService.getCarDTO(id);
    }

    @Operation(summary = "Добавить автомобиль")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public CarDTO create(@RequestBody CreateCarDTO dto) {
        return carService.create(dto);
    }

    @Operation(summary = "Удалить автомобиль")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void delete(@PathVariable UUID id) {
        carService.delete(id);
    }

    @Operation(summary = "Управление доступностью тест-драйва")
    @PatchMapping("/{id}/test-drive")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void setTestDriveAvailability(@PathVariable UUID id, @RequestParam boolean available) {
        carService.setTestDriveAvailability(id, available);
    }
}
