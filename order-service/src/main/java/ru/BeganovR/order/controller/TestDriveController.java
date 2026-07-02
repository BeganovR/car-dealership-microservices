package ru.BeganovR.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.order.dto.CreateTestDriveRequestDTO;
import ru.BeganovR.order.dto.TestDriveRequestDTO;
import ru.BeganovR.order.security.SecurityService;
import ru.BeganovR.order.service.TestDriveService;

import java.util.List;

@RestController
@RequestMapping("/api/test-drives")
@RequiredArgsConstructor
public class TestDriveController {

    private final TestDriveService testDriveService;
    private final SecurityService securityService;

    @Operation(summary = "Список заявок на тест-драйв")
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<TestDriveRequestDTO> getAll() {
        return testDriveService.getRequestsDTO(securityService.getCurrentUser());
    }

    @Operation(summary = "Подать заявку на тест-драйв")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void requestTestDrive(@RequestBody CreateTestDriveRequestDTO dto) {
        testDriveService.requestTestDrive(dto.carId(), securityService.getCurrentUser(), dto.startTime());
    }
}
