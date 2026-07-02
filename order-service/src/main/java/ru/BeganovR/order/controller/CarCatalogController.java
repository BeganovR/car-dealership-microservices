package ru.BeganovR.order.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.BeganovR.order.dto.CarCatalogDTO;
import ru.BeganovR.order.grpc.StorageGrpcClient;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarCatalogController {

    private final StorageGrpcClient storageGrpcClient;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<CarCatalogDTO> getAvailableCars() {
        return storageGrpcClient.getAvailableCars();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public CarCatalogDTO getAvailableCarById(@PathVariable UUID id) {
        return storageGrpcClient.getAvailableCarById(id);
    }
}
