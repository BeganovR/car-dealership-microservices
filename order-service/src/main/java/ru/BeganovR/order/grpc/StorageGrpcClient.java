package ru.BeganovR.order.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import ru.BeganovR.grpc.CarCatalogServiceGrpc;
import ru.BeganovR.grpc.CarResponse;
import ru.BeganovR.grpc.GetAvailableCarByIdRequest;
import ru.BeganovR.grpc.GetAvailableCarsRequest;
import ru.BeganovR.grpc.GetAvailableCarsResponse;
import ru.BeganovR.order.domain.exceptions.DomainValidationException;
import ru.BeganovR.order.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.order.domain.exceptions.StorageServiceUnavailableException;
import ru.BeganovR.order.dto.CarCatalogDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class StorageGrpcClient {

    @GrpcClient("storage-service")
    private CarCatalogServiceGrpc.CarCatalogServiceBlockingStub stub;

    public List<CarCatalogDTO> getAvailableCars() {
        log.info("Calling storage-service gRPC: getAvailableCars");
        try {
            GetAvailableCarsResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getAvailableCars(GetAvailableCarsRequest.getDefaultInstance());
            log.info("storage-service gRPC returned {} cars", response.getCarsCount());
            return response.getCarsList().stream().map(this::toDTO).toList();
        } catch (StatusRuntimeException e) {
            logGrpcError("getAvailableCars", e);
            throw mapException(e);
        }
    }

    public CarCatalogDTO getAvailableCarById(UUID id) {
        log.info("Calling storage-service gRPC: getAvailableCarById, id={}", id);
        try {
            CarResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getAvailableCarById(GetAvailableCarByIdRequest.newBuilder()
                            .setId(id.toString())
                            .build());
            log.info("storage-service gRPC returned car id={}", id);
            return toDTO(response);
        } catch (StatusRuntimeException e) {
            logGrpcError("getAvailableCarById id=" + id, e);
            throw mapException(e);
        }
    }

    private RuntimeException mapException(StatusRuntimeException e) {
        return switch (e.getStatus().getCode()) {
            case NOT_FOUND -> new EntityNotFoundException(e.getStatus().getDescription());
            case INVALID_ARGUMENT -> new DomainValidationException(e.getStatus().getDescription());
            case DEADLINE_EXCEEDED -> new StorageServiceUnavailableException("Storage service request timed out");
            default -> new StorageServiceUnavailableException("Storage service unavailable: " + e.getStatus().getCode());
        };
    }

    private void logGrpcError(String call, StatusRuntimeException e) {
        if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
            log.warn("gRPC {} not found: {}", call, e.getStatus().getDescription());
        } else {
            log.error("gRPC {} failed: status={}", call, e.getStatus(), e);
        }
    }

    private CarCatalogDTO toDTO(CarResponse car) {
        return new CarCatalogDTO(
                UUID.fromString(car.getId()),
                car.getStatus(),
                car.getBrand(),
                car.getModel(),
                car.getBody(),
                car.getDrive(),
                car.getColor(),
                car.getTransmissionType(),
                new BigDecimal(car.getPrice()),
                car.getAvailableForTestDrive(),
                car.getEngineName(),
                car.getEngineFuelType(),
                car.getEngineHorsePower(),
                car.getEngineVolume()
        );
    }
}
