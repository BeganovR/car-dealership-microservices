package ru.BeganovR.storage.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.storage.dto.AssemblyOrderDTO;
import ru.BeganovR.storage.dto.CreateAssemblyOrderDTO;
import ru.BeganovR.storage.dto.UpdateAssemblyOrderDTO;
import ru.BeganovR.storage.service.AssemblyOrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assembly-orders")
@RequiredArgsConstructor
public class AssemblyOrderController {

    private final AssemblyOrderService assemblyOrderService;

    @Operation(summary = "Список заказов на сборку")
    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public List<AssemblyOrderDTO> findAll() {
        return assemblyOrderService.findAll();
    }

    @Operation(summary = "Заказ на сборку по ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrderDTO findById(@PathVariable UUID id) {
        return assemblyOrderService.findById(id);
    }

    @Operation(summary = "Создать заказ на сборку вручную")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrderDTO create(@RequestBody CreateAssemblyOrderDTO dto) {
        return assemblyOrderService.create(dto.sourceOrderId(), dto.sourceOrderType(), dto.carId(), dto.traceId());
    }

    @Operation(summary = "Обновить заказ на сборку")
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrderDTO update(@PathVariable UUID id, @RequestBody UpdateAssemblyOrderDTO dto) {
        return assemblyOrderService.update(id, dto);
    }

    @Operation(summary = "Удалить заказ на сборку")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        assemblyOrderService.delete(id);
    }
}
